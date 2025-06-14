package com.vehicle.maintenance.entity;

import com.vehicle.maintenance.entity.enums.UserRole;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import javax.persistence.*;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.util.List;

/**
 * 用户实体
 */
@Data
@Entity
@Table(name = "users")
@EqualsAndHashCode(callSuper = true)
@ToString(exclude = {"vehicles", "repairOrders", "feedback", "operationLogs"})
public class User extends BaseEntity {
    
    @NotBlank(message = "用户名不能为空")
    @Size(min = 3, max = 50, message = "用户名长度必须在3-50个字符之间")
    @Column(unique = true, nullable = false, length = 50)
    private String username;
    
    @NotBlank(message = "密码不能为空")
    @Column(nullable = false)
    private String password;
    
    @NotBlank(message = "真实姓名不能为空")
    @Column(name = "real_name", nullable = false, length = 50)
    private String realName;
    
    @Column(length = 20)
    private String phone;
    
    @Email(message = "邮箱格式不正确")
    @Column(length = 100)
    private String email;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private UserRole role;
    
    // 关联关系
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private List<Vehicle> vehicles;
    
    @OneToMany(mappedBy = "user")
    private List<RepairOrder> repairOrders;
    
    @OneToMany(mappedBy = "user")
    private List<UserFeedback> feedback;
    
    @OneToMany(mappedBy = "user")
    private List<OperationLog> operationLogs;
    
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL)
    private Mechanic mechanic;
} 