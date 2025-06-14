package com.vehicle.maintenance.entity;

import com.vehicle.maintenance.entity.enums.FeedbackType;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

import javax.persistence.*;
import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

/**
 * 用户反馈实体
 */
@Data
@Entity
@Table(name = "user_feedback")
@EqualsAndHashCode(callSuper = true)
@ToString(exclude = {"repairOrder", "user"})
public class UserFeedback extends BaseEntity {
    
    @NotNull(message = "工单不能为空")
    @OneToOne
    @JoinColumn(name = "order_id", nullable = false)
    private RepairOrder repairOrder;
    
    @NotNull(message = "用户不能为空")
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @NotNull(message = "评分不能为空")
    @Min(value = 1, message = "评分最低为1分")
    @Max(value = 5, message = "评分最高为5分")
    @Column(nullable = false)
    private Integer rating;
    
    @Column(columnDefinition = "TEXT")
    private String comment;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "feedback_type", length = 20)
    private FeedbackType feedbackType;
} 