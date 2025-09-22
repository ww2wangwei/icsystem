package com.indochina.platform.component;

import com.indochina.platform.dto.TrajectoryPoint;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * 轨迹分析器
 * 用于分析用户拖拽轨迹的合理性，防止机器人攻击
 */
@Component
@Slf4j
public class TrajectoryAnalyzer {
    
    /**
     * 分析轨迹数据的合理性
     * 
     * @param trajectory 轨迹数据
     * @param targetPosition 目标位置
     * @param tolerance 容错范围
     * @return 是否通过验证
     */
    public boolean analyzeTrajectory(List<TrajectoryPoint> trajectory, int targetPosition, int tolerance) {
        if (trajectory == null || trajectory.isEmpty()) {
            log.warn("[轨迹验证] 轨迹数据为空");
            return false;
        }
        
        log.info("[轨迹验证] 开始分析轨迹: trajectorySize={}, targetPosition={}, tolerance={}", 
                trajectory.size(), targetPosition, tolerance);
        
        // 1. 检查最终位置
        boolean finalPositionValid = checkFinalPosition(trajectory, targetPosition, tolerance);
        log.info("[轨迹验证] 最终位置检查: {}", finalPositionValid ? "通过" : "失败");
        if (!finalPositionValid) {
            return false;
        }
        
        // 2. 检查拖拽时间
        boolean dragTimeValid = checkDragTime(trajectory);
        log.info("[轨迹验证] 拖拽时间检查: {}", dragTimeValid ? "通过" : "失败");
        if (!dragTimeValid) {
            return false;
        }
        
        // 3. 检查轨迹平滑度
        boolean smoothingValid = checkTrajectorySmoothing(trajectory);
        log.info("[轨迹验证] 轨迹平滑度检查: {}", smoothingValid ? "通过" : "失败");
        if (!smoothingValid) {
            return false;
        }
        
        // 4. 检查速度变化
        boolean speedVariationValid = checkSpeedVariation(trajectory);
        log.info("[轨迹验证] 速度变化检查: {}", speedVariationValid ? "通过" : "失败");
        if (!speedVariationValid) {
            return false;
        }
        
        log.info("[轨迹验证] 所有检查通过，验证成功");
        return true;
    }
    
    /**
     * 检查最终位置是否在容错范围内
     */
    private boolean checkFinalPosition(List<TrajectoryPoint> trajectory, int targetPosition, int tolerance) {
        TrajectoryPoint lastPoint = trajectory.get(trajectory.size() - 1);
        int finalPosition = (int) Math.round(lastPoint.getX());
        int deviation = Math.abs(finalPosition - targetPosition);
        boolean isValid = deviation <= tolerance;
        
        log.info("[最终位置检查] finalPosition={}, targetPosition={}, tolerance={}, deviation={}, 结果: {}", 
                finalPosition, targetPosition, tolerance, deviation, isValid ? "通过" : "失败");
        
        return isValid;
    }
    
    /**
     * 检查拖拽时间是否合理（不能太快或太慢）
     */
    private boolean checkDragTime(List<TrajectoryPoint> trajectory) {
        TrajectoryPoint lastPoint = trajectory.get(trajectory.size() - 1);
        long totalTime = lastPoint.getTime();
        
        // 拖拽时间应该在300ms到10s之间
        boolean isValid = totalTime >= 300 && totalTime <= 10000;
        
        log.info("[拖拽时间检查] totalTime={}ms, 要求范围: 300-10000ms, 结果: {}", 
                totalTime, isValid ? "通过" : "失败");
        
        return isValid;
    }
    
    /**
     * 检查轨迹平滑度（避免直线移动）
     */
    private boolean checkTrajectorySmoothing(List<TrajectoryPoint> trajectory) {
        if (trajectory.size() < 3) {
            log.info("[轨迹平滑度检查] 轨迹点数量={}, 要求>=3, 结果: 失败", trajectory.size());
            return false; // 轨迹点太少
        }
        
        // 计算轨迹的方向变化
        int directionChanges = 0;
        for (int i = 1; i < trajectory.size() - 1; i++) {
            double prevSlope = calculateSlope(trajectory.get(i - 1), trajectory.get(i));
            double nextSlope = calculateSlope(trajectory.get(i), trajectory.get(i + 1));
            
            if (Math.abs(prevSlope - nextSlope) > 0.1) {
                directionChanges++;
            }
        }
        
        // 应该有一定的方向变化，但不能太多
        int minChanges = 2;
        int maxChanges = trajectory.size() / 2;
        boolean isValid = directionChanges >= minChanges && directionChanges <= maxChanges;
        
        log.info("[轨迹平滑度检查] 轨迹点数={}, 方向变化次数={}, 要求范围: {}-{}, 结果: {}", 
                trajectory.size(), directionChanges, minChanges, maxChanges, isValid ? "通过" : "失败");
        
        return isValid;
    }
    
    /**
     * 检查速度变化（模拟人类拖拽行为）
     */
    private boolean checkSpeedVariation(List<TrajectoryPoint> trajectory) {
        if (trajectory.size() < 3) {
            log.info("[速度变化检查] 轨迹点数量={}, 要求>=3, 结果: 失败", trajectory.size());
            return false;
        }
        
        List<Double> speeds = new ArrayList<>();
        for (int i = 1; i < trajectory.size(); i++) {
            TrajectoryPoint prev = trajectory.get(i - 1);
            TrajectoryPoint curr = trajectory.get(i);
            
            double distance = Math.abs(curr.getX() - prev.getX());
            double time = curr.getTime() - prev.getTime();
            
            if (time > 0) {
                speeds.add(distance / time);
            }
        }
        
        if (speeds.isEmpty()) {
            log.info("[速度变化检查] 无有效速度数据, 结果: 失败");
            return false;
        }
        
        // 计算速度的标准差
        double avgSpeed = speeds.stream().mapToDouble(Double::doubleValue).average().orElse(0);
        double variance = speeds.stream()
                .mapToDouble(speed -> Math.pow(speed - avgSpeed, 2))
                .average().orElse(0);
        double stdDev = Math.sqrt(variance);
        
        // 速度应该有一定的变化，但不能变化太大
        boolean isValid = stdDev > 0.1 && stdDev < avgSpeed;
        
        log.info("[速度变化检查] 平均速度={:.3f}, 标准差={:.3f}, 要求: 标准差>0.1且<平均速度, 结果: {}", 
                avgSpeed, stdDev, isValid ? "通过" : "失败");
        
        return isValid;
    }
    
    /**
     * 计算两点间的斜率
     */
    private double calculateSlope(TrajectoryPoint p1, TrajectoryPoint p2) {
        double deltaX = p2.getX() - p1.getX();
        double deltaY = p2.getY() - p1.getY();
        return deltaX == 0 ? Double.MAX_VALUE : deltaY / deltaX;
    }
}