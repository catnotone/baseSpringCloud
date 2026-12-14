package org.huangge.service;

import org.huangge.common.config.BaseRes;
import org.huangge.controller.Req.Order.ListOrderReq;
import org.huangge.controller.Req.Order.SaveOrderReq;
import org.huangge.controller.Req.Order.UpdateOrderReq;
import org.huangge.controller.Res.Order.OrderRes;
import org.huangge.entity.Order;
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
public interface IOrderService extends IService<Order> {

    /**
     * 保存
     */
    Boolean saveOrder(SaveOrderReq reqEntity);

    /**
     * 根据主键删除
     */
    Boolean deleteOrderById(Integer id);

    /**
     * 更新
     */
    Boolean updateOrder(UpdateOrderReq reqEntity);

    /**
     * 分页列表
     */
    BaseRes< List< OrderRes>> listOrder(ListOrderReq reqEntity);

    /**
     * 根据主键查询
     */
    BaseRes<OrderRes> getOrderById(Integer id);

    Boolean cancelOrder(String orderId);

}
