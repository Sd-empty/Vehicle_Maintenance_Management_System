package com.vehicle.maintenance.service;

import com.vehicle.maintenance.entity.Mechanic;
import com.vehicle.maintenance.entity.RepairOrder;
import com.vehicle.maintenance.entity.RepairProgress;
import com.vehicle.maintenance.repository.RepairProgressRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityNotFoundException;
import java.util.List;

/**
 * 维修进度服务
 */
@Slf4j
@Service
public class RepairProgressService {

    @Autowired
    private RepairProgressRepository repairProgressRepository;

    @Autowired
    private RepairOrderService repairOrderService;

    @Autowired
    private MechanicService mechanicService;

    /**
     * 根据ID查找进度记录
     */
    public RepairProgress findById(Long id) {
        return repairProgressRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("维修进度记录不存在: " + id));
    }

    /**
     * 查找工单的所有进度记录
     */
    public List<RepairProgress> findByRepairOrderId(Long repairOrderId) {
        return repairProgressRepository.findByRepairOrderId(repairOrderId);
    }

    /**
     * 查找维修人员的进度记录
     */
    public List<RepairProgress> findByMechanicId(Long mechanicId) {
        return repairProgressRepository.findByMechanicId(mechanicId);
    }

    /**
     * 添加维修进度记录
     */
    @Transactional
    public RepairProgress addProgress(Long repairOrderId, Long mechanicId, String progressDescription, Integer progressPercentage) {
        RepairOrder repairOrder = repairOrderService.findById(repairOrderId);
        Mechanic mechanic = mechanicService.findById(mechanicId);
        
        RepairProgress progress = new RepairProgress();
        progress.setRepairOrder(repairOrder);
        progress.setMechanic(mechanic);
        progress.setProgressDescription(progressDescription);
        progress.setProgressPercentage(progressPercentage);
        
        RepairProgress savedProgress = repairProgressRepository.save(progress);
        
        log.info("添加维修进度: 工单 {}, 维修人员 {}, 进度 {}%", 
                repairOrder.getOrderNo(), 
                mechanic.getUser().getRealName(), 
                progressPercentage);
        
        return savedProgress;
    }

    /**
     * 更新维修进度记录
     */
    @Transactional
    public RepairProgress updateProgress(Long id, String progressDescription, Integer progressPercentage) {
        RepairProgress progress = findById(id);
        
        progress.setProgressDescription(progressDescription);
        progress.setProgressPercentage(progressPercentage);
        
        RepairProgress updatedProgress = repairProgressRepository.save(progress);
        
        log.info("更新维修进度: 工单 {}, 新进度 {}%", 
                progress.getRepairOrder().getOrderNo(), 
                progressPercentage);
        
        return updatedProgress;
    }

    /**
     * 删除维修进度记录
     */
    @Transactional
    public void deleteProgress(Long id) {
        RepairProgress progress = findById(id);
        repairProgressRepository.delete(progress);
        
        log.info("删除维修进度记录: 工单 {}", progress.getRepairOrder().getOrderNo());
    }

    /**
     * 查找工单的最新进度
     */
    public List<RepairProgress> findLatestProgress(Long repairOrderId) {
        return repairProgressRepository.findLatestProgress(repairOrderId);
    }

    /**
     * 获取工单的当前进度百分比
     */
    public Integer getCurrentProgress(Long repairOrderId) {
        Integer progress = repairProgressRepository.getCurrentProgress(repairOrderId);
        return progress != null ? progress : 0;
    }

    /**
     * 按时间顺序查找工单进度
     */
    public List<RepairProgress> findProgressByOrderTimeline(Long repairOrderId) {
        return repairProgressRepository.findByRepairOrderIdOrderByCreatedAtAsc(repairOrderId);
    }

    /**
     * 批量添加进度记录
     */
    @Transactional
    public List<RepairProgress> addProgressBatch(Long repairOrderId, Long mechanicId, List<ProgressUpdate> progressUpdates) {
        RepairOrder repairOrder = repairOrderService.findById(repairOrderId);
        Mechanic mechanic = mechanicService.findById(mechanicId);
        
        List<RepairProgress> progressList = progressUpdates.stream()
                .map(update -> {
                    RepairProgress progress = new RepairProgress();
                    progress.setRepairOrder(repairOrder);
                    progress.setMechanic(mechanic);
                    progress.setProgressDescription(update.getDescription());
                    progress.setProgressPercentage(update.getPercentage());
                    return progress;
                })
                .toList();
        
        List<RepairProgress> savedProgress = repairProgressRepository.saveAll(progressList);
        
        log.info("批量添加维修进度: 工单 {}, 记录数 {}", repairOrder.getOrderNo(), progressUpdates.size());
        
        return savedProgress;
    }

    /**
     * 进度更新DTO
     */
    public static class ProgressUpdate {
        private String description;
        private Integer percentage;
        
        public ProgressUpdate(String description, Integer percentage) {
            this.description = description;
            this.percentage = percentage;
        }
        
        public String getDescription() { return description; }
        public Integer getPercentage() { return percentage; }
    }
}