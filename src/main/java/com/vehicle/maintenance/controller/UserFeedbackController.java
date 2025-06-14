package com.vehicle.maintenance.controller;

import com.vehicle.maintenance.entity.UserFeedback;
import com.vehicle.maintenance.entity.enums.FeedbackType;
import com.vehicle.maintenance.service.UserFeedbackService;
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
@RequestMapping("/api/feedback")
@RequiredArgsConstructor
@Tag(name = "用户反馈", description = "用户反馈管理相关接口")
public class UserFeedbackController {

    private final UserFeedbackService userFeedbackService;

    @PostMapping
    @Operation(summary = "提交反馈", description = "用户提交维修反馈")
    public ResponseEntity<ApiResponse<UserFeedback>> submitFeedback(
            @RequestParam Long repairOrderId,
            @Valid @RequestBody UserFeedback feedback) {
        return ResponseEntity.ok(ApiResponse.success(
            userFeedbackService.submitFeedback(repairOrderId, feedback)
        ));
    }

    @GetMapping("/my")
    @Operation(summary = "获取我的反馈", description = "获取当前用户的所有反馈")
    public ResponseEntity<ApiResponse<List<UserFeedback>>> getMyFeedback() {
        return ResponseEntity.ok(ApiResponse.success(userFeedbackService.getCurrentUserFeedback()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "获取反馈详情", description = "获取指定反馈的详细信息")
    public ResponseEntity<ApiResponse<UserFeedback>> getFeedbackById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success(userFeedbackService.findById(id)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "更新反馈", description = "更新指定的反馈信息")
    public ResponseEntity<ApiResponse<UserFeedback>> updateFeedback(
            @PathVariable Long id,
            @Valid @RequestBody UserFeedback feedback) {
        return ResponseEntity.ok(ApiResponse.success(userFeedbackService.updateFeedback(id, feedback)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除反馈", description = "删除指定的反馈")
    public ResponseEntity<ApiResponse<?>> deleteFeedback(@PathVariable Long id) {
        userFeedbackService.deleteFeedback(id);
        return ResponseEntity.ok(ApiResponse.success("反馈删除成功"));
    }

    @GetMapping("/list")
    @PreAuthorize("hasAnyRole('MECHANIC', 'ADMIN')")
    @Operation(summary = "获取反馈列表", description = "获取所有用户反馈")
    public ResponseEntity<ApiResponse<Page<UserFeedback>>> listFeedback(
            @RequestParam(required = false) FeedbackType type,
            Pageable pageable) {
        return ResponseEntity.ok(ApiResponse.success(userFeedbackService.findAll(type, pageable)));
    }

    @GetMapping("/order/{repairOrderId}")
    @Operation(summary = "获取工单反馈", description = "获取指定工单的反馈信息")
    public ResponseEntity<ApiResponse<UserFeedback>> getFeedbackByOrderId(@PathVariable Long repairOrderId) {
        return userFeedbackService.findByRepairOrderId(repairOrderId)
                .map(feedback -> ResponseEntity.ok(ApiResponse.success(feedback)))
                .orElse(ResponseEntity.ok(ApiResponse.success(null)));
    }

    @GetMapping("/statistics")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "反馈统计", description = "获取用户反馈相关的统计数据")
    public ResponseEntity<ApiResponse<?>> getFeedbackStatistics() {
        return ResponseEntity.ok(ApiResponse.success(userFeedbackService.getFeedbackStatistics()));
    }

    @GetMapping("/negative")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "获取负面反馈", description = "获取所有负面反馈列表")
    public ResponseEntity<ApiResponse<List<UserFeedback>>> getNegativeFeedback() {
        return ResponseEntity.ok(ApiResponse.success(userFeedbackService.findNegativeFeedback()));
    }
} 