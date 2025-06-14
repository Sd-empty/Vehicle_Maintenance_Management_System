package com.vehicle.maintenance.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import java.time.LocalDate;
import java.util.List;

/**
 * 车辆实体
 */
@Data
@Entity
@Table(name = "vehicles")
@EqualsAndHashCode(callSuper = true, exclude = {"user"})
@ToString(exclude = {"user", "repairOrders"})
public class Vehicle extends BaseEntity {
    
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @NotBlank(message = "车牌号不能为空")
    @Column(name = "license_plate", unique = true, nullable = false, length = 20)
    private String licensePlate;
    
    @NotBlank(message = "品牌不能为空")
    @Column(nullable = false, length = 50)
    private String brand;
    
    @NotBlank(message = "型号不能为空")
    @Column(nullable = false, length = 50)
    private String model;
    
    @Column(length = 20)
    private String color;
    
    @Column(length = 50)
    private String vin;
    
    @Column(name = "engine_number", length = 50)
    private String engineNumber;
    
    @Column(name = "purchase_date")
    private LocalDate purchaseDate;
    
    // 关联关系
    @OneToMany(mappedBy = "vehicle")
    private List<RepairOrder> repairOrders;
} 