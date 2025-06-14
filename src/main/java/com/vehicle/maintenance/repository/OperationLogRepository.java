package com.vehicle.maintenance.repository;

import com.vehicle.maintenance.entity.OperationLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 操作日志数据访问接口
 */
@Repository
public interface OperationLogRepository extends JpaRepository<OperationLog, Long> {
    
    /**
     * 查找用户的操作日志
     */
    List<OperationLog> findByUserId(Long userId);
    
    /**
     * 分页查找用户的操作日志
     */
    Page<OperationLog> findByUserId(Long userId, Pageable pageable);
    
    /**
     * 根据操作类型查找
     */
    List<OperationLog> findByOperation(String operation);
    
    /**
     * 查找特定表的操作日志
     */
    List<OperationLog> findByTableName(String tableName);
    
    /**
     * 查找特定记录的操作日志
     */
    List<OperationLog> findByTableNameAndRecordId(String tableName, Long recordId);
    
    /**
     * 查找时间段内的操作日志
     */
    List<OperationLog> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
    
    /**
     * 查找特定用户在特定时间段的操作日志   
     */
    @Query("SELECT ol FROM OperationLog ol " +
           "WHERE ol.user.id = :userId " +
           "AND ol.createdAt BETWEEN :start AND :end " +
           "ORDER BY ol.createdAt DESC")
    List<OperationLog> findUserOperationsByPeriod(@Param("userId") Long userId,
                                                  @Param("start") LocalDateTime start,
                                                  @Param("end") LocalDateTime end);
    
    /**
     * 统计各操作类型的数量
     */
    @Query("SELECT ol.operation, COUNT(ol) FROM OperationLog ol GROUP BY ol.operation")
    List<Object[]> countByOperationType();
    
    /**
     * 按时间倒序查找最近的操作日志
     */
    List<OperationLog> findTopNByOrderByCreatedAtDesc(Pageable pageable);
    
    /**
     * 根据用户ID查询操作日志，按创建时间倒序排序
     */
    Page<OperationLog> findByUserIdOrderByCreatedAtDesc(Long userId, Pageable pageable);
    
    /**
     * 查询最近的操作日志，按创建时间倒序排序
     */
    List<OperationLog> findTop10ByOrderByCreatedAtDesc();
    
    /**
     * 根据时间范围查询操作日志，按创建时间倒序排序
     */
    List<OperationLog> findByCreatedAtBetweenOrderByCreatedAtDesc(LocalDateTime startDate, LocalDateTime endDate);

    /**
     * 根据时间范围分页查询操作日志
     */
    Page<OperationLog> findByCreatedAtBetween(LocalDateTime startTime, LocalDateTime endTime, Pageable pageable);
} 
