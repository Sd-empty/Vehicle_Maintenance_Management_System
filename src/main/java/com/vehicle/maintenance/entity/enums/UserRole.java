package com.vehicle.maintenance.entity.enums;

/**
 * 用户角色枚举
 */
public enum UserRole {
    /**
     * 普通用户
     */
    USER("普通用户"),
    
    /**
     * 维修人员
     */
    MECHANIC("维修人员"),
    
    /**
     * 系统管理员
     */
    ADMIN("系统管理员");
    
    private final String description;
    
    UserRole(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
} 