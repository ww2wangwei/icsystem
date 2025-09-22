package com.indochina.platform.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.indochina.platform.service.BaseService;

import java.util.List;

/**
 * 基础服务实现类，提供通用的CRUD操作
 * @param <M> Mapper类型
 * @param <T> 实体类型
 */
public class BaseServiceImpl<M extends BaseMapper<T>, T> extends ServiceImpl<M, T> implements BaseService<T> {

    @Override
    public Page<T> page(Page<T> page, QueryWrapper<T> queryWrapper) {
        return super.page(page, queryWrapper);
    }

    @Override
    public List<T> list(QueryWrapper<T> queryWrapper) {
        return super.list(queryWrapper);
    }

    @Override
    public T getById(Long id) {
        return super.getById(id);
    }

    @Override
    public boolean save(T entity) {
        return super.save(entity);
    }

    @Override
    public boolean updateById(T entity) {
        return super.updateById(entity);
    }

    @Override
    public boolean removeById(Long id) {
        return super.removeById(id);
    }

    @Override
    public boolean removeByIds(List<Long> ids) {
        return super.removeByIds(ids);
    }
}