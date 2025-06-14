package com.vehicle.maintenance.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import javax.persistence.*;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * 材料消耗记录实体
 */ 
@Data
@Entity
@Table(name = "material_records")
@EqualsAndHashCode(callSuper = true)
@ToString(exclude = {"repairOrder", "mechanic"})
public class MaterialRecord extends BaseEntity {
    
    @NotNull(message = "工单不能为空")
    @ManyToOne
    @JoinColumn(name = "order_id", nullable = false)
    private RepairOrder repairOrder;
    
    @NotNull(message = "记录人员不能为空")
    @ManyToOne
    @JoinColumn(name = "mechanic_id", nullable = false)
    private Mechanic mechanic;
    
    @NotBlank(message = "材料名称不能为空")
    @Column(name = "material_name", nullable = false, length = 100)
    private String materialName;
    
    @NotNull(message = "数量不能为空")
    @DecimalMin(value = "0.0", message = "数量必须大于0")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal quantity;
    
    @NotBlank(message = "单位不能为空")
    @Column(nullable = false, length = 20)
    private String unit;
    
    @NotNull(message = "单价不能为空")
    @DecimalMin(value = "0.0", message = "单价必须大于等于0")
    @Column(name = "unit_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;
    
    @NotNull(message = "总价不能为空")
    @DecimalMin(value = "0.0", message = "总价必须大于等于0")
    @Column(name = "total_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalPrice;
} 
