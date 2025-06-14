package com.vehicle.maintenance.controller;

import com.vehicle.maintenance.entity.OperationLog;
import com.vehicle.maintenance.service.OperationLogService;
import com.vehicle.maintenance.utils.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/operation-logs")
@RequiredArgsConstructor
@Tag(name = "操作日志", description = "系统操作日志管理相关接口")
public class OperationLogController {

    private final OperationLogService operationLogService;

    @GetMapping("/my")
    @Operation(summary = "获取我的操作日志", description = "获取当前用户的操作日志")
    public ResponseEntity<ApiResponse<Page<OperationLog>>> getMyOperationLogs(Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(
            operationLogService.getCurrentUserLogs(pageable)
        ));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "获取日志详情", description = "获取指定操作日志的详细信息")
    public ResponseEntity<ApiResponse<OperationLog>> getOperationLogById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(operationLogService.findById(id)));
    }

    @GetMapping("/list")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "获取日志列表", description = "获取所有操作日志")
    public ResponseEntity<ApiResponse<Page<OperationLog>>> listOperationLogs(
            @RequestParam(required = false) String operation,
            @RequestParam(required = false) String tableName,
            @RequestParam(required = false) Long recordId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
            Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(
            operationLogService.findAll(operation, tableName, recordId, startTime, endTime, pageable)
        ));
    }

    @GetMapping("/recent")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "获取最近操作", description = "获取最近的10条操作日志")
    public ResponseEntity<ApiResponse<List<OperationLog>>> getRecentOperationLogs() {
        return ResponseEntity.ok(ApiResponse.success(operationLogService.findRecentLogs()));
    }

    @GetMapping("/table/{tableName}/{recordId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "获取表记录日志", description = "获取指定表记录的所有操作日志")
    public ResponseEntity<ApiResponse<List<OperationLog>>> getTableLogs(
            @PathVariable String tableName,
            @PathVariable Long recordId) {
        return ResponseEntity.ok(ApiResponse.success(
            operationLogService.getTableLogs(tableName, recordId)
        ));
    }

    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "日志统计", description = "获取操作日志相关的统计数据")
    public ResponseEntity<ApiResponse<?>> getOperationLogStatistics() {
        return ResponseEntity.ok(ApiResponse.success(operationLogService.getOperationLogStatistics()));
    }

    @GetMapping("/search")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "搜索日志", description = "根据条件搜索操作日志")
    public ResponseEntity<ApiResponse<Page<OperationLog>>> searchOperationLogs(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
            Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(
            operationLogService.searchLogs(keyword, startTime, endTime, pageable)
        ));
    }
} 