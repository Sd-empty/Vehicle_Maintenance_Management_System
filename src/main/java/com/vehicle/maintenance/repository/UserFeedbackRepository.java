package com.vehicle.maintenance.repository;

import com.vehicle.maintenance.entity.UserFeedback;
import com.vehicle.maintenance.entity.enums.FeedbackType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 用户反馈数据访问接口
 */
@Repository
public interface UserFeedbackRepository extends JpaRepository<UserFeedback, Long> {
    
    /**
     * 根据工单ID查找反馈
     */
    Optional<UserFeedback> findByRepairOrderId(Long repairOrderId);
    
    /**
     * 查找用户的所有反馈
     */
    List<UserFeedback> findByUserId(Long userId);
    
    /**
     * 根据反馈类型查找
     */
    List<UserFeedback> findByFeedbackType(FeedbackType feedbackType);

    /**
     * 分页根据反馈类型查找
     */
    Page<UserFeedback> findByFeedbackType(FeedbackType feedbackType, Pageable pageable);
    
    /**
     * 查找特定评分的反馈
     */
    List<UserFeedback> findByRating(Integer rating);
    
    /**
     * 查找低评分反馈
     */
    List<UserFeedback> findByRatingLessThanEqual(Integer rating);

    /**
     * 查找高评分反馈
     */
    List<UserFeedback> findByRatingGreaterThanEqual(Integer rating);
    
    /**
     * 统计各评分的数量
     */
    @Query("SELECT f.rating, COUNT(f) FROM UserFeedback f GROUP BY f.rating ORDER BY f.rating")
    List<Object[]> countByRating();
    
    /**
     * 计算平均评分
     */
    @Query("SELECT AVG(f.rating) FROM UserFeedback f")
    Double getAverageRating();
    
    /**
     * 查找涉及特定维修人员的负面反馈
     */
    @Query("SELECT f FROM UserFeedback f " +
           "JOIN f.repairOrder r " +
           "JOIN r.orderMechanics om " +
           "WHERE om.mechanic.id = :mechanicId " +
           "AND (f.feedbackType = 'COMPLAINT' OR f.rating < 3)")
    List<UserFeedback> findNegativeFeedbackByMechanic(@Param("mechanicId") Long mechanicId);
    
    /**
     * 统计各反馈类型的数量
     */
    @Query("SELECT f.feedbackType, COUNT(f) FROM UserFeedback f GROUP BY f.feedbackType")
    List<Object[]> countByFeedbackType();
} 
