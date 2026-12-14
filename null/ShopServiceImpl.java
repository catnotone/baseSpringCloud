package org.huangge.orderservice.service.impl;

import org.huangge.orderservice.controller.Req.Shop.ListShopReq;
import org.huangge.orderservice.controller.Req.Shop.SaveShopReq;
import org.huangge.orderservice.controller.Req.Shop.UpdateShopReq;
import org.huangge.orderservice.controller.Res.Shop.ShopRes;
import org.huangge.orderservice.service.IShopService;
import org.huangge.orderservice.entity.Shop;
import org.huangge.orderservice.config.common.BaseRes;
import org.huangge.orderservice.config.common.util.BeanUtils;
import org.huangge.orderservice.config.common.util.QueryWrapperUtils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author huangge
 * @since 2026-11-16
 */
@Slf4j
@Service
public class ShopServiceImpl extends ServiceImpl<ShopMapper, Shop> implements IShopService {

    @Resource
    ShopMapper dataMapper;

    @Override
    public Boolean saveShop(SaveShopReq reqEntity) {
        Shop entity = BeanUtils.convertor(reqEntity, Shop.class);
        BaseRes.isNull(entity, "保存失败");
        return this.save(entity);
    }

    @Override
    public Boolean deleteShopById(Integer id) {
        return this.removeById(id);
    }

    @Override
    public Boolean updateShop(UpdateShopReq reqEntity) {
        UpdateWrapper<Shop> updateWrapper = QueryWrapperUtils.dealWithUpdate(reqEntity, new UpdateWrapper<>());
        return dataMapper.update(new Shop(), updateWrapper) > 0;
    }

    @Override
    public BaseRes< List< ShopRes>> listShop(ListShopReq reqEntity) {
        QueryWrapper<Shop> queryWrapper = QueryWrapperUtils.dealWithQuery(reqEntity, new QueryWrapper<>());
        queryWrapper.orderByDesc("shop_id");
        Page<Shop> page = new Page<>(reqEntity.getPageNum(), reqEntity.getPageSize());
        page = dataMapper.selectPage(page, queryWrapper);
        List<ShopRes> data = BeanUtils.pojoDtoCollectionConvertor(page.getRecords(), ShopRes.class);
        return BaseRes.SuccessLimit(page, data);
    }

    @Override
    public BaseRes<ShopRes> getShopById(Integer id) {
        ShopRes data = dataMapper.getShopById(id);
        BaseRes.isNull(data, "数据不存在");
        return BaseRes.Success(data);
    }
}
