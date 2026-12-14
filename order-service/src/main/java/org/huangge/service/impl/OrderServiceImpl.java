package org.huangge.service.impl;

import org.huangge.common.config.BaseRes;
import org.huangge.common.config.util.BeanUtils;
import org.huangge.common.config.util.QueryWrapperUtils;
import org.huangge.controller.Req.Order.ListOrderReq;
import org.huangge.controller.Req.Order.SaveOrderReq;
import org.huangge.controller.Req.Order.UpdateOrderReq;
import org.huangge.controller.Res.Order.OrderRes;
import org.huangge.mapper.OrderMapper;
import org.huangge.service.IOrderService;
import org.huangge.entity.Order;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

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
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements IOrderService {

    @Resource
    OrderMapper dataMapper;

    @Override
    public Boolean saveOrder(SaveOrderReq reqEntity) {
        Order entity = BeanUtils.convertor(reqEntity, Order.class);
        BaseRes.isNull(entity, "保存失败");
        //雪花算法

        return this.save(entity);
    }

    @Override
    public Boolean deleteOrderById(Integer id) {
        return this.removeById(id);
    }

    @Override
    public Boolean updateOrder(UpdateOrderReq reqEntity) {
        UpdateWrapper<Order> updateWrapper = QueryWrapperUtils.dealWithUpdate(reqEntity, new UpdateWrapper<>());
        return dataMapper.update(new Order(), updateWrapper) > 0;
    }

    @Override
    public BaseRes< List< OrderRes>> listOrder(ListOrderReq reqEntity) {
        QueryWrapper<Order> queryWrapper = QueryWrapperUtils.dealWithQuery(reqEntity, new QueryWrapper<>());
        queryWrapper.orderByDesc("order_id");
        Page<Order> page = new Page<>(reqEntity.getPageNum(), reqEntity.getPageSize());
        page = dataMapper.selectPage(page, queryWrapper);
        List<OrderRes> data = BeanUtils.pojoDtoCollectionConvertor(page.getRecords(), OrderRes.class);
        return BaseRes.SuccessLimit(page, data);
    }

    @Override
    public BaseRes<OrderRes> getOrderById(Integer id) {
        OrderRes data = dataMapper.getOrderById(id);
        BaseRes.isNull(data, "数据不存在");
        return BaseRes.Success(data);
    }

    @Override
    public Boolean cancelOrder(String orderId) {
       Optional<Order> order = dataMapper.getOne(new QueryWrapper<Order>().eq("order_id", orderId));
       if (order.isPresent())
       {
           order.get().setPayStatus(2);
           updateById(order.get());
           return true;
       }
       return false;
    }
}
