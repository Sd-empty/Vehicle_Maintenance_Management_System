package com.vehicle.maintenance.repository;

import com.vehicle.maintenance.entity.RepairProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 维修进度数据访问接口
 */
@Repository
public interface RepairProgressRepository extends JpaRepository<RepairProgress, Long> {
    
    /**
     * 查找工单的所有进度记录
     */
    List<RepairProgress> findByRepairOrderId(Long repairOrderId);
    
    /**
     * 查找维修人员的进度记录
     */
    List<RepairProgress> findByMechanicId(Long mechanicId);
    
    /**
     * 查找工单的最新进度
     */
    @Query("SELECT rp FROM RepairProgress rp " +
           "WHERE rp.repairOrder.id = :orderId " +
           "ORDER BY rp.createdAt DESC")
    List<RepairProgress> findLatestProgress(@Param("orderId") Long orderId);
    
    /**
     * 获取工单的当前进度百分比
     */
    @Query("SELECT MAX(rp.progressPercentage) FROM RepairProgress rp " +
           "WHERE rp.repairOrder.id = :orderId")
    Integer getCurrentProgress(@Param("orderId") Long orderId);
    
    /**
     * 按时间顺序查找工单进度
     */
    List<RepairProgress> findByRepairOrderIdOrderByCreatedAtAsc(Long repairOrderId);
} 