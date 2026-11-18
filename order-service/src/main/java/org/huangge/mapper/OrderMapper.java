package org.huangge.mapper;

import org.huangge.common.config.EasyBaseMapper;
import org.huangge.entity.Order;
import org.huangge.controller.Res.Order.OrderRes;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Constants;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author huangge
 * @since 2026-11-17
 */
@Mapper
public interface OrderMapper extends EasyBaseMapper<Order> {

    @Select("select * from `order` ${ew.customSqlSegment}")
    List<OrderRes> listOrder(@Param(Constants.WRAPPER) QueryWrapper<Order> queryWrapper);

    @Select("select * from `order` where order_id = #{id} ")
    OrderRes getOrderById(@Param("id") Integer id);
}
