package com.vehicle.maintenance.service;

import com.vehicle.maintenance.entity.Mechanic;
import com.vehicle.maintenance.entity.User;
import com.vehicle.maintenance.entity.enums.MechanicStatus;
import com.vehicle.maintenance.entity.enums.UserRole;
import com.vehicle.maintenance.repository.MechanicRepository;
import com.vehicle.maintenance.security.UserPrincipal;
import com.vehicle.maintenance.utils.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.util.List;

/**
 * 维修人员服务
 */
@Slf4j
@Service
public class MechanicService {

    @Autowired
    private MechanicRepository mechanicRepository;

    @Autowired
    private UserService userService;

    /**
     * 根据ID查找维修人员
     */
    public Mechanic findById(Long id) {
        return mechanicRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("维修人员不存在: " + id));
    }

    /**
     * 根据用户ID查找维修人员
     */
    public Mechanic findByUserId(Long userId) {
        return mechanicRepository.findByUserId(userId)
                .orElseThrow(() -> new EntityNotFoundException("维修人员不存在，用户ID: " + userId));
    }

    /**
     * 获取所有维修人员
     */
    public List<Mechanic> findAll() {
        return mechanicRepository.findAll();
    }

    /**
     * 根据工种查找维修人员
     */
    public List<Mechanic> findByWorkType(String workType) {
        return mechanicRepository.findByWorkType(workType);
    }

    /**
     * 根据状态查找维修人员
     */
    public List<Mechanic> findByStatus(MechanicStatus status) {
        return mechanicRepository.findByStatus(status);
    }

    /**
     * 根据工种和状态查找维修人员
     */
    public List<Mechanic> findByWorkTypeAndStatus(String workType, MechanicStatus status) {
        return mechanicRepository.findByWorkTypeAndStatus(workType, status);
    }

    /**
     * 创建维修人员
     */
    @Transactional
    public Mechanic createMechanic(Long userId, Mechanic mechanicDetails) {
        User user = userService.findById(userId);
        
        // 检查用户角色
        if (user.getRole() != UserRole.MECHANIC) {
            throw new BusinessException("只有维修人员角色才能创建维修人员信息");
        }
        
        // 检查是否已存在维修人员信息
        if (mechanicRepository.findByUserId(userId).isPresent()) {
            throw new BusinessException("该用户已有维修人员信息");
        }
        
        mechanicDetails.setUser(user);
        mechanicDetails.setStatus(MechanicStatus.AVAILABLE);
        mechanicDetails.setTotalHours(BigDecimal.ZERO);
        mechanicDetails.setTotalIncome(BigDecimal.ZERO);
        
        Mechanic savedMechanic = mechanicRepository.save(mechanicDetails);
        log.info("创建维修人员成功: {}, 工种: {}", user.getRealName(), savedMechanic.getWorkType());
        return savedMechanic;
    }

    /**
     * 更新维修人员信息
     */
    @Transactional
    public Mechanic updateMechanic(Long id, Mechanic mechanicDetails) {
        Mechanic mechanic = findById(id);
        
        mechanic.setWorkType(mechanicDetails.getWorkType());
        mechanic.setHourlyRate(mechanicDetails.getHourlyRate());
        
        Mechanic updatedMechanic = mechanicRepository.save(mechanic);
        log.info("维修人员信息更新成功: {}", updatedMechanic.getUser().getRealName());
        return updatedMechanic;
    }

    /**
     * 更新维修人员状态
     */
    @Transactional
    public void updateStatus(Long id, MechanicStatus status) {
        Mechanic mechanic = findById(id);
        mechanic.setStatus(status);
        mechanicRepository.save(mechanic);
        log.info("维修人员状态更新: {} -> {}", mechanic.getUser().getRealName(), status);
    }

    /**
     * 删除维修人员
     */
    @Transactional
    public void deleteMechanic(Long id) {
        Mechanic mechanic = findById(id);
        mechanicRepository.delete(mechanic);
        log.info("维修人员删除成功: {}", mechanic.getUser().getRealName());
    }

    /**
     * 查找可用的维修人员（按工作负载排序）
     */
    public List<Mechanic> findAvailableMechanicsOrderByWorkload() {
        return mechanicRepository.findAvailableMechanicsOrderByWorkload(MechanicStatus.AVAILABLE);
    }

    /**
     * 查找指定工种的可用维修人员
     */
    public List<Mechanic> findAvailableMechanicsByWorkType(String workType) {
        return mechanicRepository.findByWorkTypeAndStatus(workType, MechanicStatus.AVAILABLE);
    }

    /**
     * 统计各工种的维修人员数量
     */
    public List<Object[]> countByWorkType() {
        return mechanicRepository.countByWorkType();
    }

    /**
     * 查找收入最高的前N名维修人员
     */
    public List<Mechanic> findTopMechanicsByIncome(int limit) {
        return mechanicRepository.findTopMechanicsByIncome(PageRequest.of(0, limit));
    }

    /**
     * 更新维修人员的累计工时和收入
     */
    @Transactional
    public void updateWorkStatistics(Long mechanicId, BigDecimal additionalHours, BigDecimal additionalIncome) {
        Mechanic mechanic = findById(mechanicId);
        
        mechanic.setTotalHours(mechanic.getTotalHours().add(additionalHours));
        mechanic.setTotalIncome(mechanic.getTotalIncome().add(additionalIncome));
        
        mechanicRepository.save(mechanic);
        log.info("更新维修人员工作统计: {}, 新增工时: {}, 新增收入: {}", 
                mechanic.getUser().getRealName(), additionalHours, additionalIncome);
    }

    /**
     * 自动分配维修人员（负载均衡）
     */
    public Mechanic assignMechanicByWorkType(String workType) {
        List<Mechanic> availableMechanics = findAvailableMechanicsByWorkType(workType);
        
        if (availableMechanics.isEmpty()) {
            throw new BusinessException("没有可用的" + workType + "维修人员");
        }
        
        // 选择工作负载最轻的维修人员
        return availableMechanics.stream()
                .min((m1, m2) -> m1.getTotalHours().compareTo(m2.getTotalHours()))
                .orElseThrow(() -> new BusinessException("分配维修人员失败"));
    }

    /**
     * 添加维修人员
     */
    @Transactional
    public Mechanic addMechanic(Mechanic mechanic) {
        return createMechanic(mechanic.getUser().getId(), mechanic);
    }

    /**
     * 获取当前维修人员资料
     */
    public Mechanic getCurrentMechanicProfile() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserPrincipal) {
            UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
            return findByUserId(userPrincipal.getId());
        }
        throw new BusinessException("未找到当前维修人员信息");
    }

    /**
     * 更新当前维修人员资料
     */
    @Transactional
    public Mechanic updateProfile(Mechanic mechanicDetails) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserPrincipal) {
            UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
            Mechanic mechanic = findByUserId(userPrincipal.getId());
            return updateMechanic(mechanic.getId(), mechanicDetails);
        }
        throw new BusinessException("未找到当前维修人员信息");
    }

    /**
     * 根据状态分页查询维修人员
     */
    public Page<Mechanic> findAll(MechanicStatus status, Pageable pageable) {
        if (status != null) {
            return mechanicRepository.findByStatus(status, pageable);
        }
        return mechanicRepository.findAll(pageable);
    }

    /**
     * 查找所有可用维修人员
     */
    public List<Mechanic> findAvailableMechanics() {
        return findByStatus(MechanicStatus.AVAILABLE);
    }

    /**
     * 获取维修人员统计信息
     */
    public MechanicStatistics getMechanicStatistics() {
        long totalMechanics = mechanicRepository.count();
        long availableMechanics = mechanicRepository.countByStatus(MechanicStatus.AVAILABLE);
        long busyMechanics = mechanicRepository.countByStatus(MechanicStatus.BUSY);
        List<Object[]> workTypeCounts = countByWorkType();
        List<Mechanic> topMechanics = findTopMechanicsByIncome(5);
        
        return new MechanicStatistics(
            totalMechanics,
            availableMechanics,
            busyMechanics,
            workTypeCounts,
            topMechanics
        );
    }

    /**
     * 维修人员统计信息类
     */
    public static class MechanicStatistics {
        private final long totalMechanics;
        private final long availableMechanics;
        private final long busyMechanics;
        private final List<Object[]> workTypeCounts;
        private final List<Mechanic> topMechanics;
        
        public MechanicStatistics(long totalMechanics, long availableMechanics, long busyMechanics,
                                List<Object[]> workTypeCounts, List<Mechanic> topMechanics) {
            this.totalMechanics = totalMechanics;
            this.availableMechanics = availableMechanics;
            this.busyMechanics = busyMechanics;
            this.workTypeCounts = workTypeCounts;
            this.topMechanics = topMechanics;
        }
        
        public long getTotalMechanics() { return totalMechanics; }
        public long getAvailableMechanics() { return availableMechanics; }
        public long getBusyMechanics() { return busyMechanics; }
        public List<Object[]> getWorkTypeCounts() { return workTypeCounts; }
        public List<Mechanic> getTopMechanics() { return topMechanics; }
    }
} 