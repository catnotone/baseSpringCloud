package org.huangge.service.impl;

import org.huangge.controller.Req.Shop.ListShopReq;
import org.huangge.controller.Req.Shop.SaveShopReq;
import org.huangge.controller.Req.Shop.UpdateShopReq;
import org.huangge.controller.Res.Shop.ShopRes;
import org.huangge.mapper.ShopMapper;
import org.huangge.service.IShopService;
import org.huangge.entity.Shop;
import org.huangge.config.common.BaseRes;
import org.huangge.config.common.util.BeanUtils;
import org.huangge.config.common.util.QueryWrapperUtils;
import org.huangge.es.ShopEsService;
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
 * @since 2026-11-17
 */
@Slf4j
@Service
public class ShopServiceImpl extends ServiceImpl<ShopMapper, Shop> implements IShopService {

    @Resource
    ShopMapper dataMapper;

    @Resource
    ShopEsService shopEsService;

    @Override
    public Boolean saveShop(SaveShopReq reqEntity) {
        Shop entity = BeanUtils.convertor(reqEntity, Shop.class);
        BaseRes.isNull(entity, "保存失败");
        boolean saved = this.save(entity);
        if (saved) {
            // 新增成功后同步写入 ES 文档
//            shopEsService.index(entity);
        }
        return saved;
    }

    @Override
    public Boolean deleteShopById(String shopId) {
        // shop 使用 MyBatis-Plus 逻辑删除：removeById 实际执行 UPDATE shop SET is_delete = 1
        boolean removed = this.removeById(shopId);
        if (removed) {
            // ES 文档不再由应用层硬删除：软删除产生的 UPDATE 事件会由 canal adapter 同步为
            // ES 文档里 is_delete = 1，searchShop 只查 is_delete = 2，从而过滤掉已删除商品。
            // （若此处硬删除，canal 随后又会把该行重新 upsert 回来，产生无意义的反复写入）
//            shopEsService.delete(shopId);
        }
        return removed;
    }

    @Override
    public Boolean updateShop(UpdateShopReq reqEntity) {
        UpdateWrapper<Shop> updateWrapper = QueryWrapperUtils.dealWithUpdate(reqEntity, new UpdateWrapper<>());
        boolean updated = dataMapper.update(new Shop(), updateWrapper) > 0;
        if (updated) {
            // 更新成功后按最新数据覆盖 ES 文档
            shopEsService.index(this.getById(reqEntity.getShopId()));
        }
        return updated;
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
    public BaseRes<ShopRes> getShopById(String shopId) {
        ShopRes data = dataMapper.getShopById(shopId);
        BaseRes.isNull(data, "数据不存在");
        return BaseRes.Success(data);
    }

    @Override
    public BaseRes<List<ShopRes>> searchShop(String keyword, Integer pageNum, Integer pageSize) {
        return shopEsService.search(keyword, pageNum, pageSize);
    }
}
