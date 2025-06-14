package com.vehicle.maintenance.entity;

import com.vehicle.maintenance.entity.enums.OrderMechanicStatus;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 工单-维修人员关联实体
 */
@Data
@Entity
@Table(name = "order_mechanics")
@EqualsAndHashCode(callSuper = true)
@ToString(exclude = {"repairOrder", "mechanic"})
public class OrderMechanic extends BaseEntity {
    
    @ManyToOne
    @JoinColumn(name = "order_id", nullable = false)
    private RepairOrder repairOrder;
    
    @ManyToOne
    @JoinColumn(name = "mechanic_id", nullable = false)
    private Mechanic mechanic;
    
    @Column(name = "assigned_at")
    private LocalDateTime assignedAt = LocalDateTime.now();
    
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private OrderMechanicStatus status = OrderMechanicStatus.ASSIGNED;
    
    @Column(name = "work_hours", precision = 5, scale = 2)
    private BigDecimal workHours = BigDecimal.ZERO;
    
    @Column(name = "labor_cost", precision = 10, scale = 2)
    private BigDecimal laborCost = BigDecimal.ZERO;
} 