package com.vehicle.maintenance.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 分配维修人员请求DTO
 */
@Data
public class AssignMechanicsRequest {
    
    @NotBlank(message = "工种不能为空")
    private String workType;
} 