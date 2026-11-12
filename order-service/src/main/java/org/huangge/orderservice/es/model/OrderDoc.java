package org.huangge.orderservice.es.model;

/**
 * 订单索引文档，对应索引 huangge_order。
 * 字段说明：
 * orderId   订单号，keyword，作为文档 _id 使用
 * name      商品名称，text + keyword 子字段（text 用于 match 全文检索，keyword 用于精确 term）
 * amount    订单金额，double，可排序/范围过滤
 * status    订单状态，keyword，如 CREATED / PAID / SHIPPED / CANCELLED
 * createTime 创建时间，date（epoch 毫秒），可排序
 */
public class OrderDoc {

    private String orderId;
    private String name;
    private double amount;
    private String status;
    private long createTime;

    public OrderDoc() {
    }

    public OrderDoc(String orderId, String name, double amount, String status, long createTime) {
        this.orderId = orderId;
        this.name = name;
        this.amount = amount;
        this.status = status;
        this.createTime = createTime;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    @Override
    public String toString() {
        return "OrderDoc{orderId='" + orderId + "', name='" + name + "', amount=" + amount
                + ", status='" + status + "', createTime=" + createTime + "}";
    }
}
