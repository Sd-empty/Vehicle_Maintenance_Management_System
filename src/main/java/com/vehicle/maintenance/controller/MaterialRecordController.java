package com.vehicle.maintenance.controller;

import com.vehicle.maintenance.entity.MaterialRecord;
import com.vehicle.maintenance.service.MaterialRecordService;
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

@RestController
@RequestMapping("/api/material-records")
@RequiredArgsConstructor
@Tag(name = "材料记录", description = "维修材料记录管理相关接口")
public class MaterialRecordController {

    private final MaterialRecordService materialRecordService;

    @PostMapping
    @PreAuthorize("hasRole('MECHANIC')")
    @Operation(summary = "添加材料记录", description = "添加新的材料使用记录")
    public ResponseEntity<ApiResponse<MaterialRecord>> addMaterialRecord(
            @RequestParam Long repairOrderId,
            @RequestParam Long mechanicId,
            @Valid @RequestBody MaterialRecord materialRecord) {
        return ResponseEntity.ok(ApiResponse.success(
            materialRecordService.addMaterialRecord(repairOrderId, mechanicId, materialRecord)
        ));
    }

    @GetMapping("/order/{repairOrderId}")
    @Operation(summary = "获取工单材料记录", description = "获取指定工单的所有材料记录")
    public ResponseEntity<ApiResponse<List<MaterialRecord>>> getMaterialRecordsByOrderId(
            @PathVariable Long repairOrderId) {
        return ResponseEntity.ok(ApiResponse.success(
            materialRecordService.findByRepairOrderId(repairOrderId)
        ));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取材料记录详情", description = "获取指定材料记录的详细信息")
    public ResponseEntity<ApiResponse<MaterialRecord>> getMaterialRecordById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(materialRecordService.findById(id)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('MECHANIC')")
    @Operation(summary = "更新材料记录", description = "更新指定的材料记录")
    public ResponseEntity<ApiResponse<MaterialRecord>> updateMaterialRecord(
            @PathVariable Long id,
            @Valid @RequestBody MaterialRecord materialRecord) {
        return ResponseEntity.ok(ApiResponse.success(
            materialRecordService.updateMaterialRecord(id, materialRecord)
        ));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('MECHANIC')")
    @Operation(summary = "删除材料记录", description = "删除指定的材料记录")
    public ResponseEntity<ApiResponse<?>> deleteMaterialRecord(@PathVariable Long id) {
        materialRecordService.deleteMaterialRecord(id);
        return ResponseEntity.ok(ApiResponse.success("材料记录删除成功"));
    }

    @GetMapping("/list")
    @PreAuthorize("hasAnyRole('MECHANIC', 'ADMIN')")
    @Operation(summary = "获取材料记录列表", description = "获取所有材料记录")
    public ResponseEntity<ApiResponse<Page<MaterialRecord>>> listMaterialRecords(Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(materialRecordService.findAll(pageable)));
    }

    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "材料统计", description = "获取材料使用相关的统计数据")
    public ResponseEntity<ApiResponse<?>> getMaterialStatistics() {
        return ResponseEntity.ok(ApiResponse.success(materialRecordService.getMaterialStatistics()));
    }

    @GetMapping("/cost/{repairOrderId}")
    @Operation(summary = "获取工单材料费用", description = "计算指定工单的材料总费用")
    public ResponseEntity<ApiResponse<BigDecimal>> getMaterialCost(@PathVariable Long repairOrderId) {
        return ResponseEntity.ok(ApiResponse.success(
            materialRecordService.calculateTotalMaterialCost(repairOrderId)
        ));
    }
} 