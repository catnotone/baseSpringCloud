package org.huangge.aiservice.service;

import lombok.extern.slf4j.Slf4j;
import org.huangge.aiservice.feign.OrderFeignClient;
import org.huangge.aiservice.feign.dto.CancelOrderReq;
import org.huangge.common.config.BaseRes;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

/**
 * 供大模型调用的「取消订单」工具。
 *
 * <p>模型从对话中抽取订单 ID，参数校验通过后由 Feign 调用 order-service。</p>
 */
@Slf4j
@Component
public class CancelOrderTools {

    private final OrderFeignClient orderFeignClient;

    public CancelOrderTools(OrderFeignClient orderFeignClient) {
        this.orderFeignClient = orderFeignClient;
    }

    @Tool(description = "取消订单。当用户要求取消、退掉或作废某个订单时调用，需要用户提供订单ID。")
    public String cancelOrder(@ToolParam(description = "要取消的订单ID，例如 10001") String orderId) {
        if (orderId == null || orderId.isBlank()) {
            return "订单ID不能为空，取消失败";
        }

        try {
            BaseRes<Boolean> res = orderFeignClient.cancelOrder(new CancelOrderReq(orderId));
            if (res != null && BaseRes.CODE_SUCCESS.equals(res.getCode())
                    && Boolean.TRUE.equals(res.getData())) {
                return "订单 " + orderId + " 已取消成功";
            }
            String msg = res == null ? "order-service 无响应" : res.getMsg();
            return "订单取消失败：" + msg;
        } catch (Exception e) {
            log.error("调用 order-service 取消订单失败, orderId={}", orderId, e);
            return "订单取消失败：" + e.getMessage();
        }
    }
}
