package com.vehicle.maintenance.service;

import com.vehicle.maintenance.entity.*;
import com.vehicle.maintenance.entity.enums.MechanicStatus;
import com.vehicle.maintenance.entity.enums.OrderMechanicStatus;
import com.vehicle.maintenance.entity.enums.OrderStatus;
import com.vehicle.maintenance.repository.RepairOrderRepository;
import com.vehicle.maintenance.security.UserPrincipal;
import com.vehicle.maintenance.utils.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * 维修工单服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RepairOrderService {

    @Autowired
    private RepairOrderRepository repairOrderRepository;

    @Autowired
    private VehicleService vehicleService;

    @Autowired
    private UserService userService;

    @Autowired
    private MechanicService mechanicService;

    @Autowired
    private OrderMechanicService orderMechanicService;

    @Autowired
    private MaterialRecordService materialRecordService;

    /**
     * 根据ID查找工单
     */
    public RepairOrder findById(Long id) {
        return repairOrderRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("维修工单不存在: " + id));
    }

    /**
     * 根据工单编号查找工单
     */
    public RepairOrder findByOrderNo(String orderNo) {
        return repairOrderRepository.findByOrderNo(orderNo)
                .orElseThrow(() -> new EntityNotFoundException("维修工单不存在: " + orderNo));
    }

    /**
     * 获取所有工单
     */
    public List<RepairOrder> findAll() {
        return repairOrderRepository.findAll();
    }

    /**
     * 分页查询工单
     */
    public Page<RepairOrder> findAll(Pageable pageable) {
        return repairOrderRepository.findAll(pageable);
    }

    /**
     * 根据状态查找工单
     */
    public List<RepairOrder> findByStatus(OrderStatus status) {
        return repairOrderRepository.findByStatus(status);
    }

    /**
     * 查找用户的工单
     */
    public List<RepairOrder> findByUserId(Long userId) {
        return repairOrderRepository.findByUserId(userId);
    }

    /**
     * 查找车辆的工单
     */
    public List<RepairOrder> findByVehicleId(Long vehicleId) {
        return repairOrderRepository.findByVehicleId(vehicleId);
    }

    /**
     * 用户提交维修申请
     */
    @Transactional
    public RepairOrder submitRepairOrder(Long userId, Long vehicleId, String description, BigDecimal estimatedHours) {
        User user = userService.findById(userId);
        Vehicle vehicle = vehicleService.findById(vehicleId);
        
        // 验证车辆所有权
        if (!vehicle.getUser().getId().equals(userId)) {
            throw new BusinessException("您没有权限为此车辆提交维修申请");
        }
        
        RepairOrder repairOrder = new RepairOrder();
        repairOrder.setOrderNo(generateOrderNo());
        repairOrder.setVehicle(vehicle);
        repairOrder.setUser(user);
        repairOrder.setDescription(description);
        repairOrder.setStatus(OrderStatus.PENDING);
        repairOrder.setEstimatedHours(estimatedHours);
        repairOrder.setTotalCost(BigDecimal.ZERO);
        repairOrder.setLaborCost(BigDecimal.ZERO);
        repairOrder.setMaterialCost(BigDecimal.ZERO);
        
        RepairOrder savedOrder = repairOrderRepository.save(repairOrder);
        log.info("用户提交维修申请成功: 工单号 {}, 车牌 {}", savedOrder.getOrderNo(), vehicle.getLicensePlate());
        
        return savedOrder;
    }

    /**
     * 自动分配维修工单
     */
    @Transactional
    public void assignRepairOrder(Long orderId, String workType) {
        RepairOrder repairOrder = findById(orderId);
        
        if (repairOrder.getStatus() != OrderStatus.PENDING) {
            throw new BusinessException("只能分配待处理状态的工单");
        }
        
        // 自动选择维修人员
        Mechanic mechanic = mechanicService.assignMechanicByWorkType(workType);
        
        // 创建工单-维修人员关联
        OrderMechanic orderMechanic = new OrderMechanic();
        orderMechanic.setRepairOrder(repairOrder);
        orderMechanic.setMechanic(mechanic);
        orderMechanic.setStatus(OrderMechanicStatus.ASSIGNED);
        orderMechanic.setAssignedAt(LocalDateTime.now());
        
        orderMechanicService.save(orderMechanic);
        
        // 更新工单状态
        repairOrder.setStatus(OrderStatus.ASSIGNED);
        repairOrder.setAssignedAt(LocalDateTime.now());
        repairOrderRepository.save(repairOrder);
        
        // 更新维修人员状态
        mechanicService.updateStatus(mechanic.getId(), MechanicStatus.BUSY);
        
        log.info("工单分配成功: 工单号 {}, 分配给维修人员 {}", repairOrder.getOrderNo(), mechanic.getUser().getRealName());
    }

    /**
     * 维修人员接受工单
     */
    @Transactional
    public void acceptOrder(Long orderId, Long mechanicId) {
        RepairOrder repairOrder = findById(orderId);
        
        // 更新工单-维修人员关联状态
        OrderMechanic orderMechanic = orderMechanicService.findByRepairOrderIdAndMechanicId(orderId, mechanicId);
        orderMechanic.setStatus(OrderMechanicStatus.ACCEPTED);
        orderMechanicService.save(orderMechanic);
        
        // 更新工单状态
        repairOrder.setStatus(OrderStatus.IN_PROGRESS);
        repairOrder.setStartedAt(LocalDateTime.now());
        repairOrderRepository.save(repairOrder);
        
        log.info("维修人员接受工单: 工单号 {}, 维修人员 {}", repairOrder.getOrderNo(), mechanicId);
    }

    /**
     * 维修人员拒绝工单
     */
    @Transactional
    public void rejectOrder(Long orderId, Long mechanicId) {
        RepairOrder repairOrder = findById(orderId);
        
        // 更新工单-维修人员关联状态
        OrderMechanic orderMechanic = orderMechanicService.findByRepairOrderIdAndMechanicId(orderId, mechanicId);
        orderMechanic.setStatus(OrderMechanicStatus.REJECTED);
        orderMechanicService.save(orderMechanic);
        
        // 重新分配工单
        repairOrder.setStatus(OrderStatus.PENDING);
        repairOrder.setAssignedAt(null);
        repairOrderRepository.save(repairOrder);
        
        // 更新维修人员状态为可用
        mechanicService.updateStatus(mechanicId, MechanicStatus.AVAILABLE);
        
        log.info("维修人员拒绝工单: 工单号 {}, 维修人员 {}, 工单已重新进入待分配状态", repairOrder.getOrderNo(), mechanicId);
    }

    /**
     * 完成维修工单
     */
    @Transactional
    public void completeOrder(Long orderId) {
        RepairOrder repairOrder = findById(orderId);
        
        if (repairOrder.getStatus() != OrderStatus.IN_PROGRESS) {
            throw new BusinessException("只能完成进行中状态的工单");
        }
        
        // 计算总费用
        BigDecimal laborCost = orderMechanicService.calculateLaborCostByOrderId(orderId);
        BigDecimal materialCost = calculateMaterialCostByOrderId(orderId);
        BigDecimal totalCost = laborCost.add(materialCost);
        
        // 更新工单费用和状态
        repairOrder.setLaborCost(laborCost);
        repairOrder.setMaterialCost(materialCost);
        repairOrder.setTotalCost(totalCost);
        repairOrder.setStatus(OrderStatus.COMPLETED);
        repairOrder.setCompletedAt(LocalDateTime.now());
        
        repairOrderRepository.save(repairOrder);
        
        // 更新维修人员状态为可用
        List<OrderMechanic> orderMechanics = orderMechanicService.findByRepairOrderId(orderId);
        for (OrderMechanic om : orderMechanics) {
            if (om.getStatus() == OrderMechanicStatus.ACCEPTED) {
                mechanicService.updateStatus(om.getMechanic().getId(), MechanicStatus.AVAILABLE);
            }
        }
        
        log.info("维修工单完成: 工单号 {}, 总费用 {}", repairOrder.getOrderNo(), totalCost);
    }

    /**
     * 取消工单
     */
    @Transactional
    public void cancelOrder(Long orderId) {
        RepairOrder repairOrder = findById(orderId);
        
        if (repairOrder.getStatus() == OrderStatus.COMPLETED) {
            throw new BusinessException("已完成的工单不能取消");
        }
        
        // 更新工单状态
        repairOrder.setStatus(OrderStatus.CANCELLED);
        repairOrderRepository.save(repairOrder);
        
        // 释放维修人员
        List<OrderMechanic> orderMechanics = orderMechanicService.findByRepairOrderId(orderId);
        for (OrderMechanic om : orderMechanics) {
            if (om.getStatus() == OrderMechanicStatus.ASSIGNED || om.getStatus() == OrderMechanicStatus.ACCEPTED) {
                mechanicService.updateStatus(om.getMechanic().getId(), MechanicStatus.AVAILABLE);
            }
        }
        
        log.info("工单取消: 工单号 {}", repairOrder.getOrderNo());
    }

    /**
     * 计算工单的材料费用
     */
    private BigDecimal calculateMaterialCostByOrderId(Long orderId) {
        return materialRecordService.calculateTotalMaterialCost(orderId);
    }

    /**
     * 生成工单编号
     */
    private String generateOrderNo() {
        String prefix = "WO";
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        long count = repairOrderRepository.count() + 1;
        return String.format("%s%s%03d", prefix, timestamp, count);
    }

    /**
     * 查找待分配的工单
     */
    public List<RepairOrder> findPendingOrders() {
        return repairOrderRepository.findPendingOrders();
    }

    /**
     * 统计各状态工单数量
     */
    public List<Object[]> countByStatus() {
        return repairOrderRepository.countByStatus();
    }

    /**
     * 统计车型维修次数和平均费用
     */
    public List<Object[]> statisticsByVehicleModel() {
        return repairOrderRepository.statisticsByVehicleModel();
    }

    /**
     * 按月统计维修费用
     */
    public List<Object[]> monthlyStatistics(LocalDateTime start, LocalDateTime end) {
        return repairOrderRepository.monthlyStatistics(start, end);
    }

    /**
     * 查找有负面反馈的工单
     */
    public List<RepairOrder> findOrdersWithNegativeFeedback() {
        return repairOrderRepository.findOrdersWithNegativeFeedback();
    }

    /**
     * 统计未完成的工单（按工种）
     */
    public List<Object[]> countUnfinishedOrdersByWorkType() {
        return repairOrderRepository.countUnfinishedOrdersByWorkType();
    }

    /**
     * 获取当前用户ID
     */
    public Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserPrincipal) {
            UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
            return userPrincipal.getId();
        }
        throw new BusinessException("未找到当前用户信息");
    }

    /**
     * 获取当前用户的维修工单
     */
    public List<RepairOrder> getCurrentUserRepairOrders() {
        Long userId = getCurrentUserId();
        return findByUserId(userId);
    }

    /**
     * 根据状态分页查询工单
     */
    public Page<RepairOrder> findAll(OrderStatus status, Pageable pageable) {
        if (status != null) {
            return repairOrderRepository.findByStatus(status, pageable);
        }
        return repairOrderRepository.findAll(pageable);
    }

    /**
     * 维修人员接受工单
     */
    @Transactional
    public void acceptRepairOrder(Long orderId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserPrincipal) {
            UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
            Long mechanicId = userPrincipal.getId();
            acceptOrder(orderId, mechanicId);
        } else {
            throw new BusinessException("未找到当前维修人员信息");
        }
    }

    /**
     * 维修人员拒绝工单
     */
    @Transactional
    public void rejectRepairOrder(Long orderId, String reason) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserPrincipal) {
            UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
            Long mechanicId = userPrincipal.getId();
            rejectOrder(orderId, mechanicId);
            log.info("维修人员拒绝工单: 工单ID {}, 原因: {}", orderId, reason);
        } else {
            throw new BusinessException("未找到当前维修人员信息");
        }
    }

    /**
     * 获取维修工单统计信息
     */
    public RepairOrderStatistics getRepairOrderStatistics() {
        List<Object[]> statusCounts = countByStatus();
        List<Object[]> vehicleModelStats = statisticsByVehicleModel();
        List<Object[]> monthlyStats = monthlyStatistics(
            LocalDateTime.now().minusMonths(12), 
            LocalDateTime.now()
        );
        
        long totalOrders = repairOrderRepository.count();
        long pendingOrders = repairOrderRepository.countByStatus(OrderStatus.PENDING);
        long inProgressOrders = repairOrderRepository.countByStatus(OrderStatus.IN_PROGRESS);
        long completedOrders = repairOrderRepository.countByStatus(OrderStatus.COMPLETED);
        
        return new RepairOrderStatistics(
            totalOrders,
            pendingOrders,
            inProgressOrders,
            completedOrders,
            statusCounts,
            vehicleModelStats,
            monthlyStats
        );
    }

    /**
     * 维修工单统计信息类
     */
    public static class RepairOrderStatistics {
        private final long totalOrders;
        private final long pendingOrders;
        private final long inProgressOrders;
        private final long completedOrders;
        private final List<Object[]> statusCounts;
        private final List<Object[]> vehicleModelStats;
        private final List<Object[]> monthlyStats;
        
        public RepairOrderStatistics(long totalOrders, long pendingOrders, long inProgressOrders, 
                                   long completedOrders, List<Object[]> statusCounts, 
                                   List<Object[]> vehicleModelStats, List<Object[]> monthlyStats) {
            this.totalOrders = totalOrders;
            this.pendingOrders = pendingOrders;
            this.inProgressOrders = inProgressOrders;
            this.completedOrders = completedOrders;
            this.statusCounts = statusCounts;
            this.vehicleModelStats = vehicleModelStats;
            this.monthlyStats = monthlyStats;
        }
        
        public long getTotalOrders() { return totalOrders; }
        public long getPendingOrders() { return pendingOrders; }
        public long getInProgressOrders() { return inProgressOrders; }
        public long getCompletedOrders() { return completedOrders; }
        public List<Object[]> getStatusCounts() { return statusCounts; }
        public List<Object[]> getVehicleModelStats() { return vehicleModelStats; }
        public List<Object[]> getMonthlyStats() { return monthlyStats; }
    }
} 