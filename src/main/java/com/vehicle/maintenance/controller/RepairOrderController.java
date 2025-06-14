package com.vehicle.maintenance.controller;

import com.vehicle.maintenance.dto.AssignMechanicsRequest;
import com.vehicle.maintenance.entity.RepairOrder;
import com.vehicle.maintenance.entity.enums.OrderStatus;
import com.vehicle.maintenance.service.RepairOrderService;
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
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/repair-orders")
@RequiredArgsConstructor
@Tag(name = "维修工单", description = "维修工单管理相关接口")
public class RepairOrderController {

    private final RepairOrderService repairOrderService;

    @PostMapping
    @Operation(summary = "提交维修申请", description = "用户提交新的维修申请")
    public ResponseEntity<ApiResponse<RepairOrder>> submitRepairOrder(
            @RequestParam Long vehicleId,
            @RequestParam String description,
            @RequestParam BigDecimal estimatedHours) {
        return ResponseEntity.ok(ApiResponse.success(
            repairOrderService.submitRepairOrder(repairOrderService.getCurrentUserId(), vehicleId, description, estimatedHours)
        ));
    }

    @GetMapping("/my")
    @Operation(summary = "获取我的工单", description = "获取当前用户的所有维修工单")
    public ResponseEntity<ApiResponse<List<RepairOrder>>> getMyRepairOrders() {
        return ResponseEntity.ok(ApiResponse.success(repairOrderService.getCurrentUserRepairOrders()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取工单详情", description = "获取指定工单的详细信息")
    public ResponseEntity<ApiResponse<RepairOrder>> getRepairOrderById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(repairOrderService.findById(id)));
    }

    @PutMapping("/{id}/cancel")
    @Operation(summary = "取消工单", description = "取消指定的维修工单")
    public ResponseEntity<ApiResponse<?>> cancelRepairOrder(@PathVariable Long id) {
        repairOrderService.cancelOrder(id);
        return ResponseEntity.ok(ApiResponse.success("工单取消成功"));
    }

    @GetMapping("/list")
    @PreAuthorize("hasAnyRole('MECHANIC', 'ADMIN')")
    @Operation(summary = "获取工单列表", description = "获取所有维修工单")
    public ResponseEntity<ApiResponse<Page<RepairOrder>>> listRepairOrders(
            @RequestParam(required = false) OrderStatus status,
            Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(repairOrderService.findAll(status, pageable)));
    }

    @PostMapping("/{id}/assign")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "分配维修人员", description = "为维修工单分配维修人员")
    public ResponseEntity<ApiResponse<String>> assignMechanics(
            @PathVariable Long id,
            @RequestBody AssignMechanicsRequest request) {
        repairOrderService.assignRepairOrder(id, request.getWorkType());
        return ResponseEntity.ok(ApiResponse.success("维修人员分配成功"));
    }

    @PutMapping("/{id}/accept")
    @PreAuthorize("hasRole('MECHANIC')")
    @Operation(summary = "接受工单", description = "维修人员接受分配的工单")
    public ResponseEntity<ApiResponse<?>> acceptRepairOrder(@PathVariable Long id) {
        repairOrderService.acceptRepairOrder(id);
        return ResponseEntity.ok(ApiResponse.success("工单接受成功"));
    }

    @PutMapping("/{id}/reject")
    @PreAuthorize("hasRole('MECHANIC')")
    @Operation(summary = "拒绝工单", description = "维修人员拒绝分配的工单")
    public ResponseEntity<ApiResponse<?>> rejectRepairOrder(
            @PathVariable Long id,
            @RequestParam String reason) {
        repairOrderService.rejectRepairOrder(id, reason);
        return ResponseEntity.ok(ApiResponse.success("工单拒绝成功"));
    }

    @PutMapping("/{id}/complete")
    @PreAuthorize("hasRole('MECHANIC')")
    @Operation(summary = "完成工单", description = "维修人员完成工单")
    public ResponseEntity<ApiResponse<?>> completeRepairOrder(@PathVariable Long id) {
        repairOrderService.completeOrder(id);
        return ResponseEntity.ok(ApiResponse.success("工单完成"));
    }

    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "工单统计", description = "获取工单相关的统计数据")
    public ResponseEntity<ApiResponse<?>> getRepairOrderStatistics() {
        return ResponseEntity.ok(ApiResponse.success(repairOrderService.getRepairOrderStatistics()));
    }
} 