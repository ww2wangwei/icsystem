package com.indochina.platform.service;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 基础服务接口，提供通用的CRUD操作
 * @param <T> 实体类型
 */
public interface BaseService<T> extends IService<T> {

    /**
     * 分页查询
     * @param page 分页参数
     * @param queryWrapper 查询条件
     * @return 分页结果
     */
    Page<T> page(Page<T> page, QueryWrapper<T> queryWrapper);

    /**
     * 根据条件查询列表
     * @param queryWrapper 查询条件
     * @return 实体列表
     */
    List<T> list(QueryWrapper<T> queryWrapper);

    /**
     * 根据ID获取实体
     * @param id 实体ID
     * @return 实体对象
     */
    T getById(Long id);

    /**
     * 保存实体
     * @param entity 实体对象
     * @return 是否成功
     */
    boolean save(T entity);

    /**
     * 更新实体
     * @param entity 实体对象
     * @return 是否成功
     */
    boolean updateById(T entity);

    /**
     * 根据ID删除实体
     * @param id 实体ID
     * @return 是否成功
     */
    boolean removeById(Long id);

    /**
     * 批量删除实体
     * @param ids ID列表
     * @return 是否成功
     */
    boolean removeByIds(List<Long> ids);
}