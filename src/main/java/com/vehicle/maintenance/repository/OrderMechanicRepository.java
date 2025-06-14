package com.vehicle.maintenance.repository;

import com.vehicle.maintenance.entity.OrderMechanic;
import com.vehicle.maintenance.entity.enums.OrderMechanicStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 工单-维修人员关联数据访问接口
 */
@Repository
public interface OrderMechanicRepository extends JpaRepository<OrderMechanic, Long> {
    
    /**
     * 查找工单的所有维修人员分配记录
     */
    List<OrderMechanic> findByRepairOrderId(Long repairOrderId);
    
    /**
     * 查找维修人员的所有工单分配记录
     */
    List<OrderMechanic> findByMechanicId(Long mechanicId);
    
    /**
     * 查找特定状态的分配记录
     */
    List<OrderMechanic> findByStatus(OrderMechanicStatus status);
    
    /**
     * 查找维修人员在某工单的分配记录
     */
    Optional<OrderMechanic> findByRepairOrderIdAndMechanicId(Long repairOrderId, Long mechanicId);
    
    /**
     * 统计维修人员的工单数量
     */
    @Query("SELECT COUNT(om) FROM OrderMechanic om WHERE om.mechanic.id = :mechanicId AND om.status = :status")
    long countByMechanicIdAndStatus(@Param("mechanicId") Long mechanicId, @Param("status") OrderMechanicStatus status);
    
    /**
     * 计算维修人员在某时间段的总工时
     */
    @Query("SELECT SUM(om.workHours) FROM OrderMechanic om " +
           "WHERE om.mechanic.id = :mechanicId " +
           "AND om.status = 'COMPLETED' " +
           "AND om.repairOrder.completedAt BETWEEN :start AND :end")
    Double sumWorkHoursByMechanicAndPeriod(@Param("mechanicId") Long mechanicId,
                                          @Param("start") LocalDateTime start,
                                          @Param("end") LocalDateTime end);
    
    /**
     * 查找维修人员当前正在处理的工单
     */
    @Query("SELECT om FROM OrderMechanic om " +
           "WHERE om.mechanic.id = :mechanicId " +
           "AND om.status IN ('ASSIGNED', 'ACCEPTED')")
    List<OrderMechanic> findActiveTasks(@Param("mechanicId") Long mechanicId);
} 