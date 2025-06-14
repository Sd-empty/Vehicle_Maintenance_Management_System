package com.vehicle.maintenance.controller;

import com.vehicle.maintenance.entity.Mechanic;
import com.vehicle.maintenance.entity.enums.MechanicStatus;
import com.vehicle.maintenance.service.MechanicService;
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
@RequestMapping("/api/mechanics")
@RequiredArgsConstructor
@Tag(name = "维修人员管理", description = "维修人员管理相关接口")
public class MechanicController {

    private final MechanicService mechanicService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "添加维修人员", description = "管理员添加新的维修人员")
    public ResponseEntity<ApiResponse<Mechanic>> addMechanic(@Valid @RequestBody Mechanic mechanic) {
        return ResponseEntity.ok(ApiResponse.success(mechanicService.addMechanic(mechanic)));
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('MECHANIC')")
    @Operation(summary = "获取我的信息", description = "获取当前维修人员的详细信息")
    public ResponseEntity<ApiResponse<Mechanic>> getMyProfile() {
        return ResponseEntity.ok(ApiResponse.success(mechanicService.getCurrentMechanicProfile()));
    }

    @PutMapping("/my")
    @PreAuthorize("hasRole('MECHANIC')")
    @Operation(summary = "更新我的信息", description = "更新当前维修人员的信息")
    public ResponseEntity<ApiResponse<Mechanic>> updateMyProfile(@Valid @RequestBody Mechanic mechanic) {
        return ResponseEntity.ok(ApiResponse.success(mechanicService.updateProfile(mechanic)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('MECHANIC', 'ADMIN')")
    @Operation(summary = "获取维修人员详情", description = "获取指定维修人员的详细信息")
    public ResponseEntity<ApiResponse<Mechanic>> getMechanicById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(mechanicService.findById(id)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "更新维修人员信息", description = "管理员更新指定维修人员的信息")
    public ResponseEntity<ApiResponse<Mechanic>> updateMechanic(
            @PathVariable Long id,
            @Valid @RequestBody Mechanic mechanic) {
        return ResponseEntity.ok(ApiResponse.success(mechanicService.updateMechanic(id, mechanic)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "删除维修人员", description = "管理员删除指定的维修人员")
    public ResponseEntity<ApiResponse<?>> deleteMechanic(@PathVariable Long id) {
        mechanicService.deleteMechanic(id);
        return ResponseEntity.ok(ApiResponse.success("维修人员删除成功"));
    }

    @GetMapping("/list")
    @PreAuthorize("hasAnyRole('MECHANIC', 'ADMIN')")
    @Operation(summary = "获取维修人员列表", description = "获取所有维修人员列表")
    public ResponseEntity<ApiResponse<Page<Mechanic>>> listMechanics(
            @RequestParam(required = false) MechanicStatus status,
            Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(mechanicService.findAll(status, pageable)));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "更新维修人员状态", description = "管理员更新维修人员的工作状态")
    public ResponseEntity<ApiResponse<?>> updateMechanicStatus(
            @PathVariable Long id,
            @RequestParam MechanicStatus status) {
        mechanicService.updateStatus(id, status);
        return ResponseEntity.ok(ApiResponse.success("状态更新成功"));
    }

    @GetMapping("/available")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "获取可用维修人员", description = "获取当前可用的维修人员列表")
    public ResponseEntity<ApiResponse<List<Mechanic>>> getAvailableMechanics() {
        return ResponseEntity.ok(ApiResponse.success(mechanicService.findAvailableMechanics()));
    }

    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "维修人员统计", description = "获取维修人员相关的统计数据")
    public ResponseEntity<ApiResponse<?>> getMechanicStatistics() {
        return ResponseEntity.ok(ApiResponse.success(mechanicService.getMechanicStatistics()));
    }
} 