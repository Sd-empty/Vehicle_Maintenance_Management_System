package com.vehicle.maintenance.repository;

import com.vehicle.maintenance.entity.Vehicle;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 车辆数据访问接口
 */
@Repository
public interface VehicleRepository extends JpaRepository<Vehicle, Long> {
    
    /**
     * 根据车牌号查找车辆
     */
    Optional<Vehicle> findByLicensePlate(String licensePlate);
    
    /**
     * 检查车牌号是否存在
     */
    boolean existsByLicensePlate(String licensePlate);
    
    /**
     * 根据用户ID查找车辆
     */
    List<Vehicle> findByUserId(Long userId);
    
    /**
     * 根据品牌查找车辆
     */
    List<Vehicle> findByBrand(String brand);
    
    /**
     * 根据品牌和型号查找车辆
     */
    List<Vehicle> findByBrandAndModel(String brand, String model);
    
    /**
     * 统计各品牌车辆数
     */
    @Query("SELECT v.brand, COUNT(v) FROM Vehicle v GROUP BY v.brand")
    List<Object[]> countByBrand();
    
    /**
     * 查找某用户的车辆数量
     */
    @Query("SELECT COUNT(v) FROM Vehicle v WHERE v.user.id = :userId")
    long countByUserId(@Param("userId") Long userId);
    
    /**
     * 模糊查询车牌号
     */
    List<Vehicle> findByLicensePlateContaining(String keyword);

    /**
     * 分页模糊查询车牌号
     */
    Page<Vehicle> findByLicensePlateContaining(String keyword, Pageable pageable);

    /**
     * 分页根据品牌查找车辆
     */
    Page<Vehicle> findByBrand(String brand, Pageable pageable);

    /**
     * 分页根据品牌和型号查找车辆
     */
    Page<Vehicle> findByBrandAndModel(String brand, String model, Pageable pageable);
} 
