package com.vehicle.maintenance.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import javax.persistence.*;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 维修进度记录实体
 */
@Data
@Entity
@Table(name = "repair_progress")
@EqualsAndHashCode(callSuper = true)
@ToString(exclude = {"repairOrder", "mechanic"})
public class RepairProgress extends BaseEntity {
    
    @NotNull(message = "工单不能为空")
    @ManyToOne
    @JoinColumn(name = "order_id", nullable = false)
    private RepairOrder repairOrder;
    
    @NotNull(message = "维修人员不能为空")
    @ManyToOne
    @JoinColumn(name = "mechanic_id", nullable = false)
    private Mechanic mechanic;
    
    @NotBlank(message = "进度描述不能为空")
    @Column(name = "progress_description", columnDefinition = "TEXT", nullable = false)
    private String progressDescription;
    
    @Min(value = 0, message = "进度百分比最小为0")
    @Max(value = 100, message = "进度百分比最大为100")
    @Column(name = "progress_percentage")
    private Integer progressPercentage = 0;
} 