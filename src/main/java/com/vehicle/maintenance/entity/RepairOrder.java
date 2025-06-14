package com.vehicle.maintenance.entity;

import com.vehicle.maintenance.entity.enums.OrderStatus;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 维修工单实体
 */
@Data
@Entity
@Table(name = "repair_orders")
@EqualsAndHashCode(callSuper = true)
@ToString(exclude = {"vehicle", "user", "orderMechanics", "materialRecords", "repairProgress", "feedback"})
public class RepairOrder extends BaseEntity {
    
    @NotBlank(message = "工单编号不能为空")
    @Column(name = "order_no", unique = true, nullable = false, length = 50)
    private String orderNo;
    
    @NotNull(message = "车辆不能为空")
    @ManyToOne
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;
    
    @NotNull(message = "用户不能为空")
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @NotBlank(message = "故障描述不能为空")
    @Column(columnDefinition = "TEXT", nullable = false)
    private String description;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OrderStatus status = OrderStatus.PENDING;
    
    @Column(name = "total_cost", precision = 10, scale = 2)
    private BigDecimal totalCost = BigDecimal.ZERO;
    
    @Column(name = "labor_cost", precision = 10, scale = 2)
    private BigDecimal laborCost = BigDecimal.ZERO;
    
    @Column(name = "material_cost", precision = 10, scale = 2)
    private BigDecimal materialCost = BigDecimal.ZERO;
    
    @Column(name = "estimated_hours", precision = 5, scale = 2)
    private BigDecimal estimatedHours;
    
    @Column(name = "actual_hours", precision = 5, scale = 2)
    private BigDecimal actualHours;
    
    @Column(name = "assigned_at")
    private LocalDateTime assignedAt;
    
    @Column(name = "started_at")
    private LocalDateTime startedAt;
    
    @Column(name = "completed_at")
    private LocalDateTime completedAt;
    
    // 关联关系
    @OneToMany(mappedBy = "repairOrder", cascade = CascadeType.ALL)
    private List<OrderMechanic> orderMechanics;
    
    @OneToMany(mappedBy = "repairOrder", cascade = CascadeType.ALL)
    private List<MaterialRecord> materialRecords;
    
    @OneToMany(mappedBy = "repairOrder", cascade = CascadeType.ALL)
    private List<RepairProgress> repairProgress;
    
    @OneToOne(mappedBy = "repairOrder")
    private UserFeedback feedback;
} 