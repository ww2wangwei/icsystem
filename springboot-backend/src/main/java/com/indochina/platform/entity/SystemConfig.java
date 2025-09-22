package com.indochina.platform.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 系统配置实体类
 * 对应数据库表：sys_config
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_config")
public class SystemConfig extends BaseEntity {

    /**
     * 配置键
     */
    @NotBlank(message = "配置键不能为空")
    @Size(max = 100, message = "配置键长度不能超过100个字符")
    private String configKey;

    /**
     * 配置值
     */
    private String configValue;

    /**
     * 配置名称
     */
    @Size(max = 200, message = "配置名称长度不能超过200个字符")
    private String configName;

    /**
     * 配置描述
     */
    @Size(max = 500, message = "配置描述长度不能超过500个字符")
    private String description;

    /**
     * 配置类型
     * 枚举值：system(系统配置), business(业务配置), ui(界面配置)
     */
    @Size(max = 50, message = "配置类型长度不能超过50个字符")
    private String configType;

    /**
     * 是否系统内置
     * 0: 否, 1: 是
     */
    private Integer isSystem;

    /**
     * 排序
     */
    private Integer sort;

    /**
     * 状态
     * 0: 禁用, 1: 启用
     */
    private Integer status;

    /**
     * 备注
     */
    @Size(max = 1000, message = "备注长度不能超过1000个字符")
    private String remark;
}