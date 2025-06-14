package com.vehicle.maintenance.service;

import com.vehicle.maintenance.entity.User;
import com.vehicle.maintenance.entity.Vehicle;
import com.vehicle.maintenance.repository.UserRepository;
import com.vehicle.maintenance.repository.VehicleRepository;
import com.vehicle.maintenance.security.UserPrincipal;
import com.vehicle.maintenance.utils.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityNotFoundException;
import java.util.List;

/**
 * 车辆服务类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VehicleService {

    private final VehicleRepository vehicleRepository;

    private final UserService userService;

    /**
     * 根据ID查找车辆
     */
    public Vehicle findById(Long id) {
        return vehicleRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("车辆不存在: " + id));
    }

    /**
     * 根据车牌号查找车辆
     */
    public Vehicle findByLicensePlate(String licensePlate) {
        return vehicleRepository.findByLicensePlate(licensePlate)
                .orElseThrow(() -> new EntityNotFoundException("车辆不存在: " + licensePlate));
    }

    /**
     * 获取用户的所有车辆
     */
    public List<Vehicle> findByUserId(Long userId) {
        return vehicleRepository.findByUserId(userId);
    }

    /**
     * 添加车辆
     */
    @Transactional
    public Vehicle addVehicle(Vehicle vehicle) {
        // 检查车牌号是否已存在
        if (vehicleRepository.existsByLicensePlate(vehicle.getLicensePlate())) {
            throw new BusinessException("车牌号已存在: " + vehicle.getLicensePlate());
        }

        Vehicle savedVehicle = vehicleRepository.save(vehicle);
        log.info("新增车辆成功: {}", savedVehicle.getLicensePlate());
        return savedVehicle;
    }

    /**
     * 用户添加车辆
     */
    @Transactional
    public Vehicle addVehicleForUser(Long userId, Vehicle vehicle) {
        User user = userService.findById(userId);
        vehicle.setUser(user);
        return addVehicle(vehicle);
    }

    /**
     * 更新车辆信息
     */
    @Transactional
    public Vehicle updateVehicle(Long id, Vehicle vehicleDetails) {
        Vehicle vehicle = findById(id);
        
        // 检查车牌号是否被其他车辆使用
        if (!vehicle.getLicensePlate().equals(vehicleDetails.getLicensePlate()) &&
            vehicleRepository.existsByLicensePlate(vehicleDetails.getLicensePlate())) {
            throw new BusinessException("车牌号已存在: " + vehicleDetails.getLicensePlate());
        }
        
        // 更新车辆信息
        vehicle.setLicensePlate(vehicleDetails.getLicensePlate());
        vehicle.setBrand(vehicleDetails.getBrand());
        vehicle.setModel(vehicleDetails.getModel());
        vehicle.setColor(vehicleDetails.getColor());
        vehicle.setVin(vehicleDetails.getVin());
        vehicle.setEngineNumber(vehicleDetails.getEngineNumber());
        vehicle.setPurchaseDate(vehicleDetails.getPurchaseDate());
        
        Vehicle updatedVehicle = vehicleRepository.save(vehicle);
        log.info("车辆信息更新成功: {}", updatedVehicle.getLicensePlate());
        return updatedVehicle;
    }

    /**
     * 删除车辆
     */
    @Transactional
    public void deleteVehicle(Long id) {
        Vehicle vehicle = findById(id);
        vehicleRepository.delete(vehicle);
        log.info("车辆删除成功: {}", vehicle.getLicensePlate());
    }

    /**
     * 根据品牌查找车辆
     */
    public List<Vehicle> findByBrand(String brand) {
        return vehicleRepository.findByBrand(brand);
    }

    /**
     * 根据品牌和型号查找车辆
     */
    public List<Vehicle> findByBrandAndModel(String brand, String model) {
        return vehicleRepository.findByBrandAndModel(brand, model);
    }

    /**
     * 模糊查询车牌号
     */
    public List<Vehicle> findByLicensePlateContaining(String keyword) {
        return vehicleRepository.findByLicensePlateContaining(keyword);
    }

    /**
     * 统计各品牌车辆数量
     */
    public List<Object[]> countByBrand() {
        return vehicleRepository.countByBrand();
    }

    /**
     * 统计用户的车辆数量
     */
    public long countByUserId(Long userId) {
        return vehicleRepository.countByUserId(userId);
    }

    /**
     * 检查车牌号是否存在
     */
    public boolean existsByLicensePlate(String licensePlate) {
        return vehicleRepository.existsByLicensePlate(licensePlate);
    }

    /**
     * 验证车辆所有权
     */
    public boolean isVehicleOwnedByUser(Long vehicleId, Long userId) {
        Vehicle vehicle = findById(vehicleId);
        return vehicle.getUser().getId().equals(userId);
    }

    /**
     * 获取当前用户的车辆
     */
    public List<Vehicle> getCurrentUserVehicles() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserPrincipal) {
            UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
            return findByUserId(userPrincipal.getId());
        }
        throw new BusinessException("未找到当前用户信息");
    }

    /**
     * 分页查询所有车辆
     */
    public Page<Vehicle> findAll(Pageable pageable) {
        return vehicleRepository.findAll(pageable);
    }

    /**
     * 搜索车辆
     */
    public Page<Vehicle> searchVehicles(String licensePlate, String brand, String model, Pageable pageable) {
        if (licensePlate != null && !licensePlate.trim().isEmpty()) {
            return vehicleRepository.findByLicensePlateContaining(licensePlate, pageable);
        }
        if (brand != null && !brand.trim().isEmpty() && model != null && !model.trim().isEmpty()) {
            return vehicleRepository.findByBrandAndModel(brand, model, pageable);
        }
        if (brand != null && !brand.trim().isEmpty()) {
            return vehicleRepository.findByBrand(brand, pageable);
        }
        return vehicleRepository.findAll(pageable);
    }

    /**
     * 获取车辆统计信息
     */
    public VehicleStatistics getVehicleStatistics() {
        long totalVehicles = vehicleRepository.count();
        List<Object[]> brandCounts = countByBrand();
        
        return new VehicleStatistics(totalVehicles, brandCounts);
    }

    /**
     * 车辆统计信息类
     */
    public static class VehicleStatistics {
        private final long totalVehicles;
        private final List<Object[]> brandCounts;
        
        public VehicleStatistics(long totalVehicles, List<Object[]> brandCounts) {
            this.totalVehicles = totalVehicles;
            this.brandCounts = brandCounts;
        }
        
        public long getTotalVehicles() { return totalVehicles; }
        public List<Object[]> getBrandCounts() { return brandCounts; }
    }
} 