package org.huangge.entity;

import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.huangge.common.config.QueryMethodWrapper;
import org.huangge.common.config.QueryType;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * <p>
 * 
 * </p>
 *
 * @author huangge
 * @since 2026-11-17
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("`order`")
public class Order implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 订单ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    @QueryMethodWrapper(method = QueryType.IN, value = "order_id")
    private String orderId;

    /**
     * 用户ID
     */
    @TableField("user_id")
    @QueryMethodWrapper(method = QueryType.IN, value = "user_id")
    private String userId;

    /**
     * 下单时间
     */
    @TableField("order_time")
    @QueryMethodWrapper(method = QueryType.IN, value = "order_time")
    private String orderTime;

    /**
     * 支付时间
     */
    @TableField("pay_time")
    @QueryMethodWrapper(method = QueryType.IN, value = "pay_time")
    private String payTime;

    /**
     * 支付状态 1：待支付 2：已支付 3：已过期 4.已取消
     */
    @TableField("pay_status")
    @QueryMethodWrapper(method = QueryType.IN, value = "pay_status")
    private Integer payStatus;

    /**
     * 支付方式 1：微信 2：支付宝
     */
    @TableField("type")
    @QueryMethodWrapper(method = QueryType.IN, value = "type")
    private Integer type;

    /**
     * 订单过期时间
     */
    @TableField("out_time")
    @QueryMethodWrapper(method = QueryType.IN, value = "out_time")
    private String outTime;

    /**
     * 创建时间
     */
    @TableField("create_time")
    @QueryMethodWrapper(method = QueryType.IN, value = "create_time")
    private String createTime;

    /**
     * 更新时间
     */
    @TableField("update_time")
    @QueryMethodWrapper(method = QueryType.IN, value = "update_time")
    private String updateTime;

    /**
     * 是否删除 1：是 2：否
     */
    @TableField("is_delete")
    @QueryMethodWrapper(method = QueryType.IN, value = "is_delete")
    @TableLogic(value = "2", delval = "1")
    private Integer isDelete;

}
