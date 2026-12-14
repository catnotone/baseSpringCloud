package org.huangge.es.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 商品 ES 文档，字段与 shop 表 / 索引 mapping 对应。
 * 时间统一用 "yyyy-MM-dd HH:mm:ss" 字符串存储。
 *
 * @author huangge
 * @since 2026-11-17
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShopDoc implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 商品ID */
    @JsonProperty("shop_id")
    private String shopId;

    /** 商品名称 */
    @JsonProperty("shop_name")
    private String shopName;

    /** 商品描述 */
    @JsonProperty("shop_describtion")
    private String shopDescribtion;

    /** 商品价格，索引中为 scaled_float(×100) */
    @JsonProperty("shop_price")
    private BigDecimal shopPrice;

    /** 商品库存 */
    @JsonProperty("shop_inventory")
    private Integer shopInventory;

    /** 上架时间 */
    @JsonProperty("up_time")
    private String upTime;

    /** 下架时间 */
    @JsonProperty("down_time")
    private String downTime;

    /** 创建时间 */
    @JsonProperty("create_time")
    private String createTime;

    /** 更新时间 */
    @JsonProperty("update_time")
    private String updateTime;

    /** 是否删除：1 已删除，2 未删除（对应 shop.is_delete，检索时只查 2） */
    @JsonProperty("is_delete")
    private Integer isDelete;
}
