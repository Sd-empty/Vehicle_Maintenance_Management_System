package com.vehicle.maintenance.entity;

import com.vehicle.maintenance.entity.enums.MechanicStatus;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import javax.persistence.*;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

/**
 * 维修人员实体
 */
@Data
@Entity
@Table(name = "mechanics")
@EqualsAndHashCode(callSuper = true, exclude = {"user"})
@ToString(exclude = {"user", "orderMechanics", "materialRecords", "repairProgress"})
public class Mechanic extends BaseEntity {
    
    @OneToOne
    @JoinColumn(name = "user_id", unique = true, nullable = false)
    private User user;
    
    @NotBlank(message = "工种不能为空")
    @Column(name = "work_type", nullable = false, length = 50)
    private String workType;
    
    @NotNull(message = "时薪不能为空")
    @DecimalMin(value = "0.0", message = "时薪必须大于等于0")
    @Column(name = "hourly_rate", nullable = false, precision = 10, scale = 2)
    private BigDecimal hourlyRate;
    
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private MechanicStatus status = MechanicStatus.AVAILABLE;
    
    @Column(name = "total_hours", precision = 10, scale = 2)
    private BigDecimal totalHours = BigDecimal.ZERO;
    
    @Column(name = "total_income", precision = 10, scale = 2)
    private BigDecimal totalIncome = BigDecimal.ZERO;
    
    // 关联关系
    @OneToMany(mappedBy = "mechanic")
    private List<OrderMechanic> orderMechanics;
    
    @OneToMany(mappedBy = "mechanic")
    private List<MaterialRecord> materialRecords;
    
    @OneToMany(mappedBy = "mechanic")
    private List<RepairProgress> repairProgress;
} 