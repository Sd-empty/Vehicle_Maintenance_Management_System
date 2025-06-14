package com.vehicle.maintenance.service;

import com.vehicle.maintenance.entity.OrderMechanic;
import com.vehicle.maintenance.entity.enums.OrderMechanicStatus;
import com.vehicle.maintenance.repository.OrderMechanicRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 工单-维修人员关联服务
 */
@Slf4j
@Service
public class OrderMechanicService {

    @Autowired
    private OrderMechanicRepository orderMechanicRepository;

    /**
     * 保存工单-维修人员关联
     */
    @Transactional
    public OrderMechanic save(OrderMechanic orderMechanic) {
        return orderMechanicRepository.save(orderMechanic);
    }

    /**
     * 查找工单的所有维修人员分配记录
     */
    public List<OrderMechanic> findByRepairOrderId(Long repairOrderId) {
        return orderMechanicRepository.findByRepairOrderId(repairOrderId);
    }

    /**
     * 查找维修人员的所有工单分配记录
     */
    public List<OrderMechanic> findByMechanicId(Long mechanicId) {
        return orderMechanicRepository.findByMechanicId(mechanicId);
    }

    /**
     * 查找维修人员在某工单的分配记录
     */
    public OrderMechanic findByRepairOrderIdAndMechanicId(Long repairOrderId, Long mechanicId) {
        return orderMechanicRepository.findByRepairOrderIdAndMechanicId(repairOrderId, mechanicId)
                .orElseThrow(() -> new EntityNotFoundException("未找到工单分配记录"));
    }

    /**
     * 查找维修人员当前正在处理的工单
     */
    public List<OrderMechanic> findActiveTasks(Long mechanicId) {
        return orderMechanicRepository.findActiveTasks(mechanicId);
    }

    /**
     * 更新工作时间和工时费
     */
    @Transactional
    public void updateWorkHoursAndCost(Long orderMechanicId, BigDecimal workHours) {
        OrderMechanic orderMechanic = orderMechanicRepository.findById(orderMechanicId)
                .orElseThrow(() -> new EntityNotFoundException("工单分配记录不存在"));
        
        orderMechanic.setWorkHours(workHours);
        // 计算工时费：工作时间 * 时薪
        BigDecimal laborCost = workHours.multiply(orderMechanic.getMechanic().getHourlyRate());
        orderMechanic.setLaborCost(laborCost);
        
        orderMechanicRepository.save(orderMechanic);
        
        log.info("更新工作时间和工时费: 维修人员 {}, 工时 {}小时, 工时费 {}", 
                orderMechanic.getMechanic().getUser().getRealName(), workHours, laborCost);
    }

    /**
     * 完成工单分配（设置为已完成状态）
     */
    @Transactional
    public void completeOrderMechanic(Long orderMechanicId, BigDecimal actualWorkHours) {
        OrderMechanic orderMechanic = orderMechanicRepository.findById(orderMechanicId)
                .orElseThrow(() -> new EntityNotFoundException("工单分配记录不存在"));
        
        // 更新工作时间和费用
        updateWorkHoursAndCost(orderMechanicId, actualWorkHours);
        
        // 设置为已完成状态
        orderMechanic.setStatus(OrderMechanicStatus.COMPLETED);
        orderMechanicRepository.save(orderMechanic);
        
        log.info("工单分配完成: 维修人员 {}, 实际工时 {}小时", 
                orderMechanic.getMechanic().getUser().getRealName(), actualWorkHours);
    }

    /**
     * 计算工单的总工时费
     */
    public BigDecimal calculateLaborCostByOrderId(Long orderId) {
        List<OrderMechanic> orderMechanics = findByRepairOrderId(orderId);
        return orderMechanics.stream()
                .filter(om -> om.getStatus() == OrderMechanicStatus.COMPLETED)
                .map(OrderMechanic::getLaborCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 计算维修人员在某时间段的总工时
     */
    public Double sumWorkHoursByMechanicAndPeriod(Long mechanicId, LocalDateTime start, LocalDateTime end) {
        Double totalHours = orderMechanicRepository.sumWorkHoursByMechanicAndPeriod(mechanicId, start, end);
        return totalHours != null ? totalHours : 0.0;
    }

    /**
     * 统计维修人员的工单数量
     */
    public long countByMechanicIdAndStatus(Long mechanicId, OrderMechanicStatus status) {
        return orderMechanicRepository.countByMechanicIdAndStatus(mechanicId, status);
    }

    /**
     * 查找特定状态的分配记录
     */
    public List<OrderMechanic> findByStatus(OrderMechanicStatus status) {
        return orderMechanicRepository.findByStatus(status);
    }
} 