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
     *
     * 【CPU 热点演练】负数 id 会故意触发密集计算，用于 jstack 定位代码行：
     *   GET /Order/getOrderById/-120  ->  单线程满载 120 秒
     * 正常 id（>0）仍走原来的业务逻辑，不受影响。
     */
    @GetMapping("/getOrderById/{id}")
    public BaseRes<OrderRes> getOrderById(@PathVariable("id") Integer id) {
        if (id != null && id < 0) {
            long seconds = Math.min(-id.longValue(), 600L);
            long deadline = System.currentTimeMillis() + seconds * 1000L;
            double sink = 0.0;
            while (System.currentTimeMillis() < deadline) {
                for (int i = 0; i < 20000; i++) {
                    sink += Math.sqrt(i + sink) * Math.sin(i); // <== 热点代码行：jstack 会停在这里
                }
            }
            if (sink == Double.NEGATIVE_INFINITY) { // 阻止 JIT 把死代码优化掉
                System.out.println("unreachable: " + sink);
            }
            return BaseRes.Success(); // 演练分支不查库，直接返回 200
        }
        return iOrderService.getOrderById(id);
    }

    @PutMapping("/cancelOrder")
    public BaseRes cancelOrder(@RequestBody UpdateOrderReq updateOrderReq) {
        return BaseRes.Success(iOrderService.cancelOrder(updateOrderReq.getOrderId()));
    }
}
