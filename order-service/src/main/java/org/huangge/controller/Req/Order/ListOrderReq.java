package org.huangge.controller.Req.Order;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.huangge.common.config.PageReq;
import org.huangge.common.config.QueryMethodWrapper;
import org.huangge.common.config.QueryType;

/**
 * <p>
 *  列表请求
 * </p>
 *
 * @author huangge
 * @since 2026-11-17
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class ListOrderReq extends PageReq implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 订单ID
     */
    @QueryMethodWrapper(method = QueryType.LIKE, value = "order_id")
    @TableField("order_id")
    private String orderId;

    /**
     * 用户ID
     */
    @QueryMethodWrapper(method = QueryType.LIKE, value = "user_id")
    @TableField("user_id")
    private String userId;

    /**
     * 下单时间
     */
    @QueryMethodWrapper(method = QueryType.EQ, value = "order_time")
    @TableField("order_time")
    private Date orderTime;

    /**
     * 支付时间
     */
    @QueryMethodWrapper(method = QueryType.EQ, value = "pay_time")
    @TableField("pay_time")
    private Date payTime;

    /**
     * 支付状态 1：待支付 2：已支付 3：已过期 
     */
    @QueryMethodWrapper(method = QueryType.EQ, value = "pay_status")
    @TableField("pay_status")
    private Integer payStatus;

    /**
     * 支付方式 1：微信 2：支付宝
     */
    @QueryMethodWrapper(method = QueryType.EQ, value = "type")
    @TableField("type")
    private Integer type;

    /**
     * 订单过期时间
     */
    @QueryMethodWrapper(method = QueryType.EQ, value = "out_time")
    @TableField("out_time")
    private Date outTime;

    /**
     * 创建时间
     */
    @QueryMethodWrapper(method = QueryType.EQ, value = "create_time")
    @TableField("create_time")
    private Date createTime;

    /**
     * 更新时间
     */
    @QueryMethodWrapper(method = QueryType.EQ, value = "update_time")
    @TableField("update_time")
    private Date updateTime;

    /**
     * 是否删除 1：是 2：否
     */
    @QueryMethodWrapper(method = QueryType.EQ, value = "is_delete")
    @TableField("is_delete")
    private Integer isDelete;

}
