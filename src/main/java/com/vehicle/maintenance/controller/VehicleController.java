package com.vehicle.maintenance.controller;

import com.vehicle.maintenance.entity.Vehicle;
import com.vehicle.maintenance.service.VehicleService;
import com.vehicle.maintenance.utils.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/vehicles")
@RequiredArgsConstructor
@Tag(name = "车辆管理", description = "车辆信息管理相关接口")
public class VehicleController {

    private final VehicleService vehicleService;

    @PostMapping
    @Operation(summary = "添加车辆", description = "添加新的车辆信息")
    public ResponseEntity<ApiResponse<Vehicle>> addVehicle(@Valid @RequestBody Vehicle vehicle) {
        return ResponseEntity.ok(ApiResponse.success(vehicleService.addVehicle(vehicle)));
    }

    @GetMapping("/my")
    @Operation(summary = "获取我的车辆", description = "获取当前用户的所有车辆")
    public ResponseEntity<ApiResponse<List<Vehicle>>> getMyVehicles() {
        return ResponseEntity.ok(ApiResponse.success(vehicleService.getCurrentUserVehicles()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取车辆详情", description = "获取指定车辆的详细信息")
    public ResponseEntity<ApiResponse<Vehicle>> getVehicleById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(vehicleService.findById(id)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新车辆信息", description = "更新指定车辆的信息")
    public ResponseEntity<ApiResponse<Vehicle>> updateVehicle(@PathVariable Long id, @Valid @RequestBody Vehicle vehicle) {
        return ResponseEntity.ok(ApiResponse.success(vehicleService.updateVehicle(id, vehicle)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除车辆", description = "删除指定的车辆")
    public ResponseEntity<ApiResponse<?>> deleteVehicle(@PathVariable Long id) {
        vehicleService.deleteVehicle(id);
        return ResponseEntity.ok(ApiResponse.success("车辆删除成功"));
    }

    @GetMapping("/list")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "获取所有车辆", description = "管理员获取所有车辆列表")
    public ResponseEntity<ApiResponse<Page<Vehicle>>> listVehicles(Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(vehicleService.findAll(pageable)));
    }

    @GetMapping("/search")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "搜索车辆", description = "根据条件搜索车辆")
    public ResponseEntity<ApiResponse<Page<Vehicle>>> searchVehicles(
            @RequestParam(required = false) String licensePlate,
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) String model,
            Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(vehicleService.searchVehicles(licensePlate, brand, model, pageable)));
    }

    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "车辆统计", description = "获取车辆相关的统计数据")
    public ResponseEntity<ApiResponse<?>> getVehicleStatistics() {
        return ResponseEntity.ok(ApiResponse.success(vehicleService.getVehicleStatistics()));
    }
} 