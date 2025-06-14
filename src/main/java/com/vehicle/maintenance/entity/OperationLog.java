package com.vehicle.maintenance.entity;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 操作日志实体
 */
@Data
@Entity
@Table(name = "operation_logs")
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
public class OperationLog extends BaseEntity {
    
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @Column(nullable = false, length = 50)
    private String operation;
    
    @Column(length = 500)
    private String description;
    
    @Column(name = "table_name", length = 50)
    private String tableName;
    
    @Column(name = "record_id")
    private Long recordId;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }
} 
