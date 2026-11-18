package org.huangge.controller;

import org.huangge.common.config.BaseRes;
import org.huangge.controller.Req.Order.ListOrderReq;
import org.huangge.controller.Req.Order.SaveOrderReq;
import org.huangge.controller.Req.Order.UpdateOrderReq;
import org.huangge.controller.Res.Order.OrderRes;
import org.huangge.service.IOrderService;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author huangge
 * @since 2026-11-17
 */
@Slf4j
@RestController
@RequestMapping("/Order")
public class OrderController {

    @Resource
    public IOrderService iOrderService;

    /**
     * 保存
     */
    @PostMapping("/saveOrder")
    public BaseRes saveOrder(@Valid @RequestBody SaveOrderReq reqEntity) {
        return BaseRes.Success(iOrderService.saveOrder(reqEntity));
    }

    /**
     * 根据主键删除
     */
    @DeleteMapping("/deleteOrderById/{id}")
    public BaseRes deleteOrderById(@PathVariable("id") Integer id) {
        return BaseRes.Success(iOrderService.deleteOrderById(id));
    }

    /**
     * 更新
     */
    @PutMapping("/updateOrder")
    public BaseRes updateOrder(@Valid @RequestBody UpdateOrderReq reqEntity) {
        return BaseRes.Success(iOrderService.updateOrder(reqEntity));
    }

    /**
     * 分页列表
     */
    @PostMapping("/listOrder")
    public BaseRes< List< OrderRes>> listOrder(@RequestBody ListOrderReq reqEntity) {
        return iOrderService.listOrder(reqEntity);
    }

    /**
     * 根据主键查询
     */
    @GetMapping("/getOrderById/{id}")
    public BaseRes<OrderRes> getOrderById(@PathVariable("id") Integer id) {
        return iOrderService.getOrderById(id);
    }
}
