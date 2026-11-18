package org.huangge.config.common;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.io.Serializable;
import java.util.Optional;

/**
 * 基础 Mapper，提供 Optional 风格的常用查询。
 *
 * @author huangge
 * @since 2026-11-17
 */
public interface EasyBaseMapper<T> extends BaseMapper<T> {

    /**
     * 查询单条记录。
     */
    default Optional<T> getOne(QueryWrapper<T> queryWrapper) {
        return Optional.ofNullable(selectOne(queryWrapper));
    }

    /**
     * 按主键查询单条记录。
     */
    default Optional<T> getOneById(Serializable id) {
        return Optional.ofNullable(selectById(id));
    }
}
