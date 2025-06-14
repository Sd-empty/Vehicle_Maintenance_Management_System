package com.vehicle.maintenance.service;

import com.vehicle.maintenance.entity.OperationLog;
import com.vehicle.maintenance.entity.User;
import com.vehicle.maintenance.repository.OperationLogRepository;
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
import java.time.LocalDateTime;
import java.util.List;

/**
 * 操作日志服务类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OperationLogService {

    private final OperationLogRepository operationLogRepository;

    /**
     * 记录操作日志
     */
    @Transactional
    public void logOperation(User user, String operation, String description, String tableName, Long recordId) {
        OperationLog operationLog = new OperationLog();
        operationLog.setUser(user);
        operationLog.setOperation(operation);
        operationLog.setDescription(description);
        operationLog.setTableName(tableName);
        operationLog.setRecordId(recordId);
        
        operationLogRepository.save(operationLog);
        log.info("记录操作日志: 用户={}, 操作={}, 描述={}", user.getUsername(), operation, description);
    }

    /**
     * 获取用户操作日志
     */
    public Page<OperationLog> getUserLogs(Long userId, Pageable pageable) {
        return operationLogRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable);
    }

    /**
     * 获取当前用户操作日志
     */
    public Page<OperationLog> getCurrentUserLogs(Pageable pageable) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UserPrincipal) {
            UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
            return getUserLogs(userPrincipal.getId(), pageable);
        }
        throw new BusinessException("未找到当前用户信息");
    }

    /**
     * 根据ID查找操作日志
     */
    public OperationLog findById(Long id) {
        return operationLogRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("操作日志不存在: " + id));
    }

    /**
     * 分页查询操作日志（带条件筛选）
     */
    public Page<OperationLog> findAll(String operation, String tableName, Long recordId, 
                                    LocalDateTime startTime, LocalDateTime endTime, Pageable pageable) {
        // 这里可以根据条件构建查询，简化实现先返回所有
        if (startTime != null && endTime != null) {
            return operationLogRepository.findByCreatedAtBetween(startTime, endTime, pageable);
        }
        return operationLogRepository.findAll(pageable);
    }

    /**
     * 获取指定表的日志
     */
    public List<OperationLog> getTableLogs(String tableName, Long recordId) {
        return operationLogRepository.findByTableNameAndRecordId(tableName, recordId);
    }

    /**
     * 获取最近的操作日志
     */
    public List<OperationLog> getRecentLogs(int limit) {
        return operationLogRepository.findTop10ByOrderByCreatedAtDesc();
    }

    /**
     * 获取最近的操作日志（无参数版本）
     */
    public List<OperationLog> findRecentLogs() {
        return getRecentLogs(10);
    }

    /**
     * 根据时间范围查询日志
     */
    public List<OperationLog> getLogsByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        return operationLogRepository.findByCreatedAtBetweenOrderByCreatedAtDesc(startDate, endDate);
    }

    /**
     * 获取操作日志统计信息
     */
    public OperationLogStatistics getOperationLogStatistics() {
        long totalLogs = operationLogRepository.count();
        List<OperationLog> recentLogs = findRecentLogs();
        
        // 统计今日日志数量
        LocalDateTime todayStart = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0);
        LocalDateTime todayEnd = LocalDateTime.now().withHour(23).withMinute(59).withSecond(59);
        List<OperationLog> todayLogs = getLogsByDateRange(todayStart, todayEnd);
        
        return new OperationLogStatistics(
            totalLogs,
            todayLogs.size(),
            recentLogs
        );
    }

    /**
     * 搜索操作日志
     */
    public Page<OperationLog> searchLogs(String keyword, LocalDateTime startTime, 
                                       LocalDateTime endTime, Pageable pageable) {
        if (startTime != null && endTime != null) {
            return operationLogRepository.findByCreatedAtBetween(startTime, endTime, pageable);
        }
        return operationLogRepository.findAll(pageable);
    }

    /**
     * 操作日志统计信息类
     */
    public static class OperationLogStatistics {
        private final long totalLogs;
        private final long todayLogs;
        private final List<OperationLog> recentLogs;
        
        public OperationLogStatistics(long totalLogs, long todayLogs, List<OperationLog> recentLogs) {
            this.totalLogs = totalLogs;
            this.todayLogs = todayLogs;
            this.recentLogs = recentLogs;
        }
        
        public long getTotalLogs() { return totalLogs; }
        public long getTodayLogs() { return todayLogs; }
        public List<OperationLog> getRecentLogs() { return recentLogs; }
    }
} 