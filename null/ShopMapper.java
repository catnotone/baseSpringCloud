package org.huangge.orderservice.mapper;

import org.huangge.orderservice.entity.Shop;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.huangge.orderservice.controller.Res.Shop.ShopRes;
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
 * @since 2026-11-16
 */
@Mapper
public interface ShopMapper extends BaseMapper<Shop> {

    @Select("select * from shop ${ew.customSqlSegment}")
    List<ShopRes> listShop(@Param(Constants.WRAPPER) QueryWrapper<Shop> queryWrapper);

    @Select("select * from shop where shop_id = #{id} ")
    ShopRes getShopById(@Param("id") Integer id);
}
