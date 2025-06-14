package com.vehicle.maintenance.repository;

import com.vehicle.maintenance.entity.Mechanic;
import com.vehicle.maintenance.entity.enums.MechanicStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 维修人员数据访问接口
 */
@Repository
public interface MechanicRepository extends JpaRepository<Mechanic, Long> {
    
    /**
     * 根据用户ID查找维修人员
     */
    Optional<Mechanic> findByUserId(Long userId);
    
    /**
     * 根据工种查找维修人员
     */
    List<Mechanic> findByWorkType(String workType);
    
    /**
     * 根据状态查找维修人员
     */
    List<Mechanic> findByStatus(MechanicStatus status);
    
    /**
     * 根据工种和状态查找维修人员
     */
    List<Mechanic> findByWorkTypeAndStatus(String workType, MechanicStatus status);
    
    /**
     * 查找可用的维修人员（按工时从少到多排序）
     */
    @Query("SELECT m FROM Mechanic m WHERE m.status = :status ORDER BY m.totalHours ASC")
    List<Mechanic> findAvailableMechanicsOrderByWorkload(@Param("status") MechanicStatus status);
    
    /**
     * 统计各工种的维修人员数量
     */
    @Query("SELECT m.workType, COUNT(m) FROM Mechanic m GROUP BY m.workType")
    List<Object[]> countByWorkType();
    
    /**
     * 查找收入最高的前N名维修人员
     */
    @Query("SELECT m FROM Mechanic m ORDER BY m.totalIncome DESC")
    List<Mechanic> findTopMechanicsByIncome(org.springframework.data.domain.Pageable pageable);

    /**
     * 统计各状态的维修人员数量
     */
    long countByStatus(MechanicStatus status);

    /**
     * 分页根据状态查找维修人员
     */
    Page<Mechanic> findByStatus(MechanicStatus status, Pageable pageable);
} 
