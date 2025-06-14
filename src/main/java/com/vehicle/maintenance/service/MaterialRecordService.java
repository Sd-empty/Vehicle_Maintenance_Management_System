package com.vehicle.maintenance.service;

import com.vehicle.maintenance.entity.MaterialRecord;
import com.vehicle.maintenance.entity.Mechanic;
import com.vehicle.maintenance.entity.RepairOrder;
import com.vehicle.maintenance.repository.MaterialRecordRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.util.List;

/**
 * 材料记录服务
 */
@Slf4j
@Service
public class MaterialRecordService {

    @Autowired
    private MaterialRecordRepository materialRecordRepository;

    @Autowired
    @Lazy
    private RepairOrderService repairOrderService;

    @Autowired
    private MechanicService mechanicService;

    /**
     * 根据ID查找材料记录
     */
    public MaterialRecord findById(Long id) {
        return materialRecordRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("材料记录不存在: " + id));
    }

    /**
     * 查找工单的所有材料记录
     */
    public List<MaterialRecord> findByRepairOrderId(Long repairOrderId) {
        return materialRecordRepository.findByRepairOrderId(repairOrderId);
    }

    /**
     * 查找维修人员记录的材料
     */
    public List<MaterialRecord> findByMechanicId(Long mechanicId) {
        return materialRecordRepository.findByMechanicId(mechanicId);
    }

    /**
     * 添加材料记录
     */
    @Transactional
    public MaterialRecord addMaterialRecord(Long repairOrderId, Long mechanicId, MaterialRecord materialRecord) {
        RepairOrder repairOrder = repairOrderService.findById(repairOrderId);
        Mechanic mechanic = mechanicService.findById(mechanicId);
        
        materialRecord.setRepairOrder(repairOrder);
        materialRecord.setMechanic(mechanic);
        
        // 计算总价
        BigDecimal totalPrice = materialRecord.getQuantity().multiply(materialRecord.getUnitPrice());
        materialRecord.setTotalPrice(totalPrice);
        
        MaterialRecord savedRecord = materialRecordRepository.save(materialRecord);
        
        log.info("添加材料记录: 工单 {}, 材料 {}, 数量 {}, 总价 {}", 
                repairOrder.getOrderNo(), 
                materialRecord.getMaterialName(), 
                materialRecord.getQuantity(), 
                totalPrice);
        
        return savedRecord;
    }

    /**
     * 更新材料记录
     */
    @Transactional
    public MaterialRecord updateMaterialRecord(Long id, MaterialRecord materialDetails) {
        MaterialRecord materialRecord = findById(id);
        
        materialRecord.setMaterialName(materialDetails.getMaterialName());
        materialRecord.setQuantity(materialDetails.getQuantity());
        materialRecord.setUnit(materialDetails.getUnit());
        materialRecord.setUnitPrice(materialDetails.getUnitPrice());
        
        // 重新计算总价
        BigDecimal totalPrice = materialRecord.getQuantity().multiply(materialRecord.getUnitPrice());
        materialRecord.setTotalPrice(totalPrice);
        
        MaterialRecord updatedRecord = materialRecordRepository.save(materialRecord);
        
        log.info("更新材料记录: 材料 {}, 新总价 {}", 
                materialRecord.getMaterialName(), totalPrice);
        
        return updatedRecord;
    }

    /**
     * 删除材料记录
     */
    @Transactional
    public void deleteMaterialRecord(Long id) {
        MaterialRecord materialRecord = findById(id);
        materialRecordRepository.delete(materialRecord);
        
        log.info("删除材料记录: 材料 {}", materialRecord.getMaterialName());
    }

    /**
     * 计算工单的材料总费用
     */
    public BigDecimal calculateTotalMaterialCost(Long repairOrderId) {
        BigDecimal totalCost = materialRecordRepository.sumTotalPriceByOrderId(repairOrderId);
        return totalCost != null ? totalCost : BigDecimal.ZERO;
    }

    /**
     * 统计最常用的材料（按使用次数）
     */
    public List<Object[]> findMostUsedMaterials() {
        return materialRecordRepository.findMostUsedMaterials();
    }

    /**
     * 统计材料使用量（按总金额）
     */
    public List<Object[]> findMaterialsByTotalAmount() {
        return materialRecordRepository.findMaterialsByTotalAmount();
    }

    /**
     * 查找特定材料的使用记录
     */
    public List<MaterialRecord> findByMaterialNameContaining(String materialName) {
        return materialRecordRepository.findByMaterialNameContaining(materialName);
    }

    /**
     * 批量添加材料记录
     */
    @Transactional
    public List<MaterialRecord> addMaterialRecords(Long repairOrderId, Long mechanicId, List<MaterialRecord> materialRecords) {
        RepairOrder repairOrder = repairOrderService.findById(repairOrderId);
        Mechanic mechanic = mechanicService.findById(mechanicId);
        
        for (MaterialRecord record : materialRecords) {
            record.setRepairOrder(repairOrder);
            record.setMechanic(mechanic);
            
            // 计算总价
            BigDecimal totalPrice = record.getQuantity().multiply(record.getUnitPrice());
            record.setTotalPrice(totalPrice);
        }
        
        List<MaterialRecord> savedRecords = materialRecordRepository.saveAll(materialRecords);
        
        log.info("批量添加材料记录: 工单 {}, 记录数 {}", repairOrder.getOrderNo(), materialRecords.size());
        
        return savedRecords;
    }

    /**
     * 获取工单的材料成本统计
     */
    public MaterialCostSummary getMaterialCostSummary(Long repairOrderId) {
        List<MaterialRecord> records = findByRepairOrderId(repairOrderId);
        
        BigDecimal totalCost = BigDecimal.ZERO;
        int totalItems = records.size();
        
        for (MaterialRecord record : records) {
            totalCost = totalCost.add(record.getTotalPrice());
        }
        
        return new MaterialCostSummary(totalItems, totalCost);
    }

    /**
     * 材料成本汇总类
     */
    public static class MaterialCostSummary {
        private final int totalItems;
        private final BigDecimal totalCost;
        
        public MaterialCostSummary(int totalItems, BigDecimal totalCost) {
            this.totalItems = totalItems;
            this.totalCost = totalCost;
        }
        
        public int getTotalItems() { return totalItems; }
        public BigDecimal getTotalCost() { return totalCost; }
    }

    /**
     * 分页查询所有材料记录
     */
    public Page<MaterialRecord> findAll(Pageable pageable) {
        return materialRecordRepository.findAll(pageable);
    }

    /**
     * 获取材料统计信息
     */
    public MaterialStatistics getMaterialStatistics() {
        List<Object[]> mostUsedMaterials = findMostUsedMaterials();
        List<Object[]> materialsByAmount = findMaterialsByTotalAmount();
        
        long totalRecords = materialRecordRepository.count();
        BigDecimal totalAmount = materialRecordRepository.sumAllTotalPrices();
        
        return new MaterialStatistics(
            totalRecords,
            totalAmount != null ? totalAmount : BigDecimal.ZERO,
            mostUsedMaterials,
            materialsByAmount
        );
    }

    /**
     * 材料统计信息类
     */
    public static class MaterialStatistics {
        private final long totalRecords;
        private final BigDecimal totalAmount;
        private final List<Object[]> mostUsedMaterials;
        private final List<Object[]> materialsByAmount;
        
        public MaterialStatistics(long totalRecords, BigDecimal totalAmount, 
                                List<Object[]> mostUsedMaterials, List<Object[]> materialsByAmount) {
            this.totalRecords = totalRecords;
            this.totalAmount = totalAmount;
            this.mostUsedMaterials = mostUsedMaterials;
            this.materialsByAmount = materialsByAmount;
        }
        
        public long getTotalRecords() { return totalRecords; }
        public BigDecimal getTotalAmount() { return totalAmount; }
        public List<Object[]> getMostUsedMaterials() { return mostUsedMaterials; }
        public List<Object[]> getMaterialsByAmount() { return materialsByAmount; }
    }
} 