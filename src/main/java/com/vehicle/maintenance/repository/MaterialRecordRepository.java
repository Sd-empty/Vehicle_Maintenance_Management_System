package com.vehicle.maintenance.repository;

import com.vehicle.maintenance.entity.MaterialRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 材料记录数据访问接口
 */
@Repository
public interface MaterialRecordRepository extends JpaRepository<MaterialRecord, Long> {
    
    /**
     * 查找工单的所有材料记录
     */
    List<MaterialRecord> findByRepairOrderId(Long repairOrderId);
    
    /**
     * 查找维修人员记录的材料记录
     */
    List<MaterialRecord> findByMechanicId(Long mechanicId);
    
    /**
     * 计算工单的材料总费用
     */
    @Query("SELECT SUM(mr.totalPrice) FROM MaterialRecord mr WHERE mr.repairOrder.id = :orderId")
    BigDecimal sumTotalPriceByOrderId(@Param("orderId") Long orderId);
    
    /**
     * 统计最常用的材料（按使用次数）
     */
    @Query("SELECT mr.materialName, COUNT(mr) as useCount " +
           "FROM MaterialRecord mr " +
           "GROUP BY mr.materialName " +
           "ORDER BY useCount DESC")
    List<Object[]> findMostUsedMaterials();
    
    /**
     * 统计材料使用量（按总金额）
     */
    @Query("SELECT mr.materialName, SUM(mr.totalPrice) as totalAmount " +
           "FROM MaterialRecord mr " +
           "GROUP BY mr.materialName " +
           "ORDER BY totalAmount DESC")
    List<Object[]> findMaterialsByTotalAmount();
    
    /**
     * 查找特定材料的使用记录
     */
    List<MaterialRecord> findByMaterialNameContaining(String materialName);

    /**
     * 查找高成本材料记录
     */
    @Query("SELECT mr FROM MaterialRecord mr ORDER BY mr.totalPrice DESC")
    List<MaterialRecord> findTopByOrderByTotalPriceDesc(@Param("limit") int limit);

    /**
     * 根据时间范围查找材料记录
     */
    List<MaterialRecord> findByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 计算所有材料记录的总费用
     */
    @Query("SELECT SUM(mr.totalPrice) FROM MaterialRecord mr")
    BigDecimal sumAllTotalPrices();
} 
