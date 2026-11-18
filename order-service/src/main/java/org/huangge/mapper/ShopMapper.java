package org.huangge.mapper;

import org.huangge.entity.Shop;
import org.huangge.config.common.EasyBaseMapper;
import org.huangge.controller.Res.Shop.ShopRes;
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
public interface ShopMapper extends EasyBaseMapper<Shop> {

    @Select("select * from shop ${ew.customSqlSegment}")
    List<ShopRes> listShop(@Param(Constants.WRAPPER) QueryWrapper<Shop> queryWrapper);

    @Select("select * from shop where shop_id = #{id} ")
    ShopRes getShopById(@Param("id") String id);
}
