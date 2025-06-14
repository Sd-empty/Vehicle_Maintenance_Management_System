package com.vehicle.maintenance.service;

import com.vehicle.maintenance.entity.RepairOrder;
import com.vehicle.maintenance.entity.User;
import com.vehicle.maintenance.entity.UserFeedback;
import com.vehicle.maintenance.entity.enums.FeedbackType;
import com.vehicle.maintenance.entity.enums.OrderStatus;
import com.vehicle.maintenance.repository.RepairOrderRepository;
import com.vehicle.maintenance.repository.UserFeedbackRepository;
import com.vehicle.maintenance.security.UserPrincipal;
import com.vehicle.maintenance.utils.BusinessException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.EntityNotFoundException;
import java.util.List;
import java.util.Optional;

/**
 * 用户反馈服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserFeedbackService {

    private final UserFeedbackRepository userFeedbackRepository;

    private final RepairOrderService repairOrderService;

    private final UserService userService;

    /**
     * 根据ID查找反馈
     */
    public UserFeedback findById(Long id) {
        return userFeedbackRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("用户反馈不存在: " + id));
    }

    /**
     * 根据工单ID查找反馈
     */
    public Optional<UserFeedback> findByRepairOrderId(Long repairOrderId) {
        return userFeedbackRepository.findByRepairOrderId(repairOrderId);
    }

    /**
     * 查找用户的所有反馈
     */
    public List<UserFeedback> findByUserId(Long userId) {
        return userFeedbackRepository.findByUserId(userId);
    }

    /**
     * 提交用户反馈（使用UserFeedback对象）
     */
    @Transactional
    public UserFeedback submitFeedback(Long repairOrderId, UserFeedback feedback) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserPrincipal) {
            UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
            return submitFeedback(userPrincipal.getId(), repairOrderId, 
                                feedback.getRating(), feedback.getComment(), feedback.getFeedbackType());
        }
        throw new BusinessException("未找到当前用户信息");
    }

    /**
     * 提交用户反馈（原方法）
     */
    @Transactional
    public UserFeedback submitFeedback(Long userId, Long repairOrderId, Integer rating, String comment, FeedbackType feedbackType) {
        User user = userService.findById(userId);
        RepairOrder repairOrder = repairOrderService.findById(repairOrderId);
        
        // 验证用户是否有权限为此工单提交反馈
        if (!repairOrder.getUser().getId().equals(userId)) {
            throw new BusinessException("您没有权限为此工单提交反馈");
        }
        
        // 检查工单是否已完成
        if (repairOrder.getStatus() != com.vehicle.maintenance.entity.enums.OrderStatus.COMPLETED) {
            throw new BusinessException("只能为已完成的工单提交反馈");
        }
        
        // 检查是否已存在反馈
        if (userFeedbackRepository.findByRepairOrderId(repairOrderId).isPresent()) {
            throw new BusinessException("该工单已有反馈记录");
        }
        
        UserFeedback feedback = new UserFeedback();
        feedback.setRepairOrder(repairOrder);
        feedback.setUser(user);
        feedback.setRating(rating);
        feedback.setComment(comment);
        feedback.setFeedbackType(feedbackType);
        
        UserFeedback savedFeedback = userFeedbackRepository.save(feedback);
        
        log.info("用户提交反馈: 工单 {}, 评分 {}, 类型 {}", 
                repairOrder.getOrderNo(), rating, feedbackType);
        
        return savedFeedback;
    }

    /**
     * 更新用户反馈（使用UserFeedback对象）
     */
    @Transactional
    public UserFeedback updateFeedback(Long id, UserFeedback feedbackDetails) {
        return updateFeedback(id, feedbackDetails.getRating(), 
                            feedbackDetails.getComment(), feedbackDetails.getFeedbackType());
    }

    /**
     * 更新用户反馈（原方法）
     */
    @Transactional
    public UserFeedback updateFeedback(Long id, Integer rating, String comment, FeedbackType feedbackType) {
        UserFeedback feedback = findById(id);
        
        feedback.setRating(rating);
        feedback.setComment(comment);
        feedback.setFeedbackType(feedbackType);
        
        UserFeedback updatedFeedback = userFeedbackRepository.save(feedback);
        
        log.info("更新用户反馈: 工单 {}, 新评分 {}", 
                feedback.getRepairOrder().getOrderNo(), rating);
        
        return updatedFeedback;
    }

    /**
     * 删除用户反馈
     */
    @Transactional
    public void deleteFeedback(Long id) {
        UserFeedback feedback = findById(id);
        userFeedbackRepository.delete(feedback);
        
        log.info("删除用户反馈: 工单 {}", feedback.getRepairOrder().getOrderNo());
    }

    /**
     * 根据反馈类型查找
     */
    public List<UserFeedback> findByFeedbackType(FeedbackType feedbackType) {
        return userFeedbackRepository.findByFeedbackType(feedbackType);
    }

    /**
     * 查找特定评分的反馈
     */
    public List<UserFeedback> findByRating(Integer rating) {
        return userFeedbackRepository.findByRating(rating);
    }

    /**
     * 查找低评分反馈（1-2分）
     */
    public List<UserFeedback> findLowRatingFeedback() {
        return userFeedbackRepository.findByRatingLessThanEqual(2);
    }

    /**
     * 统计各评分的数量
     */
    public List<Object[]> countByRating() {
        return userFeedbackRepository.countByRating();
    }

    /**
     * 计算平均评分
     */
    public Double getAverageRating() {
        return userFeedbackRepository.getAverageRating();
    }

    /**
     * 查找涉及特定维修人员的负面反馈
     */
    public List<UserFeedback> findNegativeFeedbackByMechanic(Long mechanicId) {
        return userFeedbackRepository.findNegativeFeedbackByMechanic(mechanicId);
    }

    /**
     * 统计各反馈类型的数量
     */
    public List<Object[]> countByFeedbackType() {
        return userFeedbackRepository.countByFeedbackType();
    }

    /**
     * 获取反馈统计信息
     */
    public FeedbackStatistics getFeedbackStatistics() {
        List<Object[]> ratingCounts = countByRating();
        List<Object[]> typeCounts = countByFeedbackType();
        Double averageRating = getAverageRating();
        
        return new FeedbackStatistics(ratingCounts, typeCounts, averageRating);
    }

    /**
     * 获取当前用户的反馈
     */
    public List<UserFeedback> getCurrentUserFeedback() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserPrincipal) {
            UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
            return findByUserId(userPrincipal.getId());
        }
        throw new BusinessException("未找到当前用户信息");
    }

    /**
     * 分页查询反馈（按类型筛选）
     */
    public Page<UserFeedback> findAll(FeedbackType feedbackType, Pageable pageable) {
        if (feedbackType != null) {
            return userFeedbackRepository.findByFeedbackType(feedbackType, pageable);
        }
        return userFeedbackRepository.findAll(pageable);
    }

    /**
     * 查找负面反馈
     */
    public List<UserFeedback> findNegativeFeedback() {
        return userFeedbackRepository.findByRatingLessThanEqual(2);
    }

    /**
     * 反馈统计信息类
     */
    public static class FeedbackStatistics {
        private final List<Object[]> ratingCounts;
        private final List<Object[]> typeCounts;
        private final Double averageRating;
        
        public FeedbackStatistics(List<Object[]> ratingCounts, List<Object[]> typeCounts, Double averageRating) {
            this.ratingCounts = ratingCounts;
            this.typeCounts = typeCounts;
            this.averageRating = averageRating;
        }
        
        public List<Object[]> getRatingCounts() { return ratingCounts; }
        public List<Object[]> getTypeCounts() { return typeCounts; }
        public Double getAverageRating() { return averageRating != null ? averageRating : 0.0; }
    }
} 