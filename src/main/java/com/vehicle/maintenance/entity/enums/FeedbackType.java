package com.vehicle.maintenance.entity.enums;

/**
 * 用户反馈类型枚举
 */
public enum FeedbackType {
    /**
     * 表扬
     */
    PRAISE("表扬"),
    
    /**
     * 投诉
     */
    COMPLAINT("投诉"),
    
    /**
     * 建议
     */
    SUGGESTION("建议");
    
    private final String description;
    
    FeedbackType(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
} 