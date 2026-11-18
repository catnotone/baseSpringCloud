package org.huangge.service;

import org.huangge.controller.Req.Shop.ListShopReq;
import org.huangge.controller.Req.Shop.SaveShopReq;
import org.huangge.controller.Req.Shop.UpdateShopReq;
import org.huangge.controller.Res.Shop.ShopRes;
import org.huangge.entity.Shop;
import org.huangge.config.common.BaseRes;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author huangge
 * @since 2026-11-17
 */
public interface IShopService extends IService<Shop> {

    /**
     * 保存
     */
    Boolean saveShop(SaveShopReq reqEntity);

    /**
     * 根据主键删除
     */
    Boolean deleteShopById(String shopId);

    /**
     * 更新
     */
    Boolean updateShop(UpdateShopReq reqEntity);

    /**
     * 分页列表
     */
    BaseRes< List< ShopRes>> listShop(ListShopReq reqEntity);

    /**
     * 根据主键查询
     */
    BaseRes<ShopRes> getShopById(String shopId);

    /**
     * 从 Elasticsearch 按关键字检索商品
     */
    BaseRes<List<ShopRes>> searchShop(String keyword, Integer pageNum, Integer pageSize);

}
