package org.huangge.entity;

import com.baomidou.mybatisplus.annotation.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import org.huangge.config.common.QueryMethodWrapper;
import org.huangge.config.common.QueryType;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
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
@TableName("shop")
public class Shop implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 商品ID
     */
    @TableId(type = IdType.ASSIGN_ID)
    @QueryMethodWrapper(method = QueryType.IN, value = "shop_id")
    private String shopId;

    /**
     * 商品名称
     */
    @TableField("shop_name")
    @QueryMethodWrapper(method = QueryType.IN, value = "shop_name")
    private String shopName;

    /**
     * 商品描述
     */
    @TableField("shop_describtion")
    @QueryMethodWrapper(method = QueryType.IN, value = "shop_describtion")
    private String shopDescribtion;

    /**
     * 商品价格
     */
    @TableField("shop_price")
    @QueryMethodWrapper(method = QueryType.IN, value = "shop_price")
    private BigDecimal shopPrice;

    /**
     * 商品库存
     */
    @TableField("shop_inventory")
    @QueryMethodWrapper(method = QueryType.IN, value = "shop_inventory")
    private Integer shopInventory;

    /**
     * 上架时间
     */
    @TableField("up_time")
    @QueryMethodWrapper(method = QueryType.IN, value = "up_time")
    private Date upTime;

    /**
     * 下架时间
     */
    @TableField("down_time")
    @QueryMethodWrapper(method = QueryType.IN, value = "down_time")
    private Date downTime;

    /**
     * 创建时间
     */
    @TableField("create_time")
    @QueryMethodWrapper(method = QueryType.IN, value = "create_time")
    private Date createTime;

    /**
     * 更新时间
     */
    @TableField("update_time")
    @QueryMethodWrapper(method = QueryType.IN, value = "update_time")
    private Date updateTime;

    /**
     * 是否删除 1：是 2：否
     */
    @TableField("is_delete")
    @QueryMethodWrapper(method = QueryType.IN, value = "is_delete")
    @TableLogic(value = "2", delval = "1")
    private Integer isDelete;

}
