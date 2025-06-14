package com.vehicle.maintenance.repository;

import com.vehicle.maintenance.entity.RepairOrder;
import com.vehicle.maintenance.entity.enums.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 维修工单数据访问接口
 */
@Repository
public interface RepairOrderRepository extends JpaRepository<RepairOrder, Long> {
    
    /**
     * 根据工单编号查找
     */
    Optional<RepairOrder> findByOrderNo(String orderNo);
    
    /**
     * 根据状态查找工单
     */
    List<RepairOrder> findByStatus(OrderStatus status);
    
    /**
     * 分页查询某状态的工单
     */
    Page<RepairOrder> findByStatus(OrderStatus status, Pageable pageable);
    
    /**
     * 查找用户的工单
     */
    List<RepairOrder> findByUserId(Long userId);
    
    /**
     * 查找车辆的工单
     */
    List<RepairOrder> findByVehicleId(Long vehicleId);
    
    /**
     * 查找某时间段内创建的工单
     */
    List<RepairOrder> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
    
    /**
     * 统计各状态工单数
     */
    @Query("SELECT r.status, COUNT(r) FROM RepairOrder r GROUP BY r.status")
    List<Object[]> countByStatus();
    
    /**
     * 查找待分配的工单
     */
    @Query("SELECT r FROM RepairOrder r WHERE r.status = 'PENDING' ORDER BY r.createdAt ASC")
    List<RepairOrder> findPendingOrders();
    
    /**
     * 统计车型维修次数和平均费用
     */
    @Query("SELECT v.brand, v.model, COUNT(r), AVG(r.totalCost) " +
           "FROM RepairOrder r JOIN r.vehicle v " +
           "WHERE r.status = 'COMPLETED' " +
           "GROUP BY v.brand, v.model")
    List<Object[]> statisticsByVehicleModel();
    
    /**
     * 按月统计维修费用
     */
    @Query("SELECT YEAR(r.completedAt), MONTH(r.completedAt), " +
           "SUM(r.totalCost), SUM(r.laborCost), SUM(r.materialCost) " +
           "FROM RepairOrder r " +
           "WHERE r.status = 'COMPLETED' AND r.completedAt BETWEEN :start AND :end " +
           "GROUP BY YEAR(r.completedAt), MONTH(r.completedAt)")
    List<Object[]> monthlyStatistics(@Param("start") LocalDateTime start, 
                                    @Param("end") LocalDateTime end);
    
    /**
     * 查找有负面反馈的工单
     */
    @Query("SELECT r FROM RepairOrder r JOIN r.feedback f " +
           "WHERE f.feedbackType = 'COMPLAINT' OR f.rating < 3")
    List<RepairOrder> findOrdersWithNegativeFeedback();
    
    /**
     * 统计未完成的工单（按工种）
     */
    @Query("SELECT m.workType, COUNT(DISTINCT r) " +
           "FROM RepairOrder r JOIN r.orderMechanics om JOIN om.mechanic m " +
           "WHERE r.status IN ('PENDING', 'ASSIGNED', 'IN_PROGRESS') " +
           "GROUP BY m.workType")
    List<Object[]> countUnfinishedOrdersByWorkType();

    /**
     * 统计指定状态的工单数量
     */
    long countByStatus(OrderStatus status);
} 
