package com.indochina.platform.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 轨迹点DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "拖拽轨迹点")
public class TrajectoryPoint {
    
    /**
     * X坐标
     */
    @NotNull(message = "X坐标不能为空")
    @Schema(description = "X坐标", example = "100.5")
    private Double x;
    
    /**
     * Y坐标
     */
    @NotNull(message = "Y坐标不能为空")
    @Schema(description = "Y坐标", example = "0.0")
    private Double y;
    
    /**
     * 时间戳（相对于开始时间的毫秒数）
     */
    @NotNull(message = "时间戳不能为空")
    @Schema(description = "时间戳（相对于开始时间的毫秒数）", example = "1000")
    private Long time;
}