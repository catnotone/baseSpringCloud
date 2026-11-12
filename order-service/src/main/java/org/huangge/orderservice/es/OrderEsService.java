package org.huangge.orderservice.es;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.Refresh;
import co.elastic.clients.elasticsearch._types.Result;
import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch._types.mapping.Property;
import co.elastic.clients.elasticsearch._types.query_dsl.Operator;
import co.elastic.clients.elasticsearch.core.BulkResponse;
import co.elastic.clients.elasticsearch.core.DeleteResponse;
import co.elastic.clients.elasticsearch.core.GetResponse;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import org.huangge.orderservice.es.model.OrderDoc;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Elasticsearch 订单 CRUD 服务。
 * 索引：huangge_order（1 分片、0 副本，mapping 见 {@link #createIndexIfNotExists()}）。
 */
@Service
public class OrderEsService {

    public static final String INDEX_NAME = "huangge_order";

    private final ElasticsearchClient client;

    public OrderEsService(ElasticsearchClient client) {
        this.client = client;
    }

    /** 索引是否已存在 */
    public boolean indexExists() throws IOException {
        return client.indices().exists(e -> e.index(INDEX_NAME)).value();
    }

    /**
     * 创建索引（含 mapping），已存在则跳过。
     *
     * @return true 表示本次新建，false 表示已存在
     */
    public boolean createIndexIfNotExists() throws IOException {
        if (indexExists()) {
            return false;
        }
        client.indices().create(c -> c
                .index(INDEX_NAME)
                .mappings(m -> m
                        .properties("orderId", Property.of(p -> p.keyword(k -> k)))
                        .properties("name", Property.of(p -> p.text(t -> t
                                .fields("keyword", Property.of(p2 -> p2.keyword(k -> k))))))
                        .properties("amount", Property.of(p -> p.double_(d -> d)))
                        .properties("status", Property.of(p -> p.keyword(k -> k)))
                        .properties("createTime", Property.of(p -> p.date(d -> d
                                .format("strict_date_optional_time||epoch_millis"))))));
        return true;
    }

    /** 删除索引（便于重复演示/测试） */
    public boolean deleteIndex() throws IOException {
        if (!indexExists()) {
            return false;
        }
        client.indices().delete(d -> d.index(INDEX_NAME));
        return true;
    }

    /** 写入（或覆盖）一条文档，refresh=wait_for 保证写入后立即可查 */
    public void save(OrderDoc doc) throws IOException {
        client.index(i -> i
                .index(INDEX_NAME)
                .id(doc.getOrderId())
                .document(doc)
                .refresh(Refresh.WaitFor));
    }

    /** 按 id 查询，不存在返回 null */
    public OrderDoc getById(String orderId) throws IOException {
        GetResponse<OrderDoc> response = client.get(g -> g.index(INDEX_NAME).id(orderId), OrderDoc.class);
        return response.found() ? response.source() : null;
    }

    /** 按 id 局部更新，文档不存在返回 null */
    public OrderDoc update(String orderId, String name, Double amount, String status) throws IOException {
        if (getById(orderId) == null) {
            return null;
        }
        Map<String, Object> partial = new HashMap<>();
        if (name != null) {
            partial.put("name", name);
        }
        if (amount != null) {
            partial.put("amount", amount);
        }
        if (status != null) {
            partial.put("status", status);
        }
        if (partial.isEmpty()) {
            return getById(orderId);
        }
        client.update(u -> u
                .index(INDEX_NAME)
                .id(orderId)
                .doc(partial)
                .refresh(Refresh.WaitFor), OrderDoc.class);
        return getById(orderId);
    }

    /** 按 id 删除；true 表示本次确实删除了文档 */
    public boolean deleteById(String orderId) throws IOException {
        DeleteResponse response = client.delete(d -> d
                .index(INDEX_NAME)
                .id(orderId)
                .refresh(Refresh.WaitFor));
        return response.result() == Result.Deleted;
    }

    /** 文档总数 */
    public long count() throws IOException {
        return client.count(c -> c.index(INDEX_NAME)).count();
    }

    /** term 条件查询（状态精确匹配）+ 分页 + 金额倒序 */
    public List<OrderDoc> searchByStatus(String status, int page, int size) throws IOException {
        SearchResponse<OrderDoc> response = client.search(s -> s
                        .index(INDEX_NAME)
                        .from(page * size)
                        .size(size)
                        .query(q -> q.term(t -> t.field("status").value(status)))
                        .sort(so -> so.field(f -> f.field("amount").order(SortOrder.Desc))),
                OrderDoc.class);
        return toList(response);
    }

    /** match 全文查询（商品名称，operator=AND 保证中文分词后所有词都命中）+ 分页 + 创建时间倒序 */
    public List<OrderDoc> searchByName(String keyword, int page, int size) throws IOException {
        SearchResponse<OrderDoc> response = client.search(s -> s
                        .index(INDEX_NAME)
                        .from(page * size)
                        .size(size)
                        .query(q -> q.match(m -> m.field("name").query(keyword).operator(Operator.And)))
                        .sort(so -> so.field(f -> f.field("createTime").order(SortOrder.Desc))),
                OrderDoc.class);
        return toList(response);
    }

    /** 一键灌入 6 条测试订单 */
    public int loadSampleData() throws IOException {
        List<OrderDoc> samples = sampleOrders();
        BulkResponse response = client.bulk(b -> {
            b.index(INDEX_NAME).refresh(Refresh.WaitFor);
            for (OrderDoc doc : samples) {
                b.operations(op -> op.index(i -> i.id(doc.getOrderId()).document(doc)));
            }
            return b;
        });
        if (response.errors()) {
            throw new IllegalStateException("批量写入失败: " + response.items());
        }
        return samples.size();
    }

    /** 测试数据：不同金额/状态，便于筛选与排序验证 */
    public static List<OrderDoc> sampleOrders() {
        List<OrderDoc> list = new ArrayList<>();
        long base = System.currentTimeMillis();
        list.add(new OrderDoc("ORD-1001", "无线蓝牙耳机", 399.00, "PAID", base - 60000));
        list.add(new OrderDoc("ORD-1002", "机械键盘", 599.00, "PAID", base - 50000));
        list.add(new OrderDoc("ORD-1003", "显示器支架", 129.00, "CREATED", base - 40000));
        list.add(new OrderDoc("ORD-1004", "27寸显示器", 1499.00, "SHIPPED", base - 30000));
        list.add(new OrderDoc("ORD-1005", "手机保护壳", 59.00, "CANCELLED", base - 20000));
        list.add(new OrderDoc("ORD-1006", "人体工学椅", 2399.00, "PAID", base - 10000));
        return list;
    }

    private static List<OrderDoc> toList(SearchResponse<OrderDoc> response) {
        return response.hits().hits().stream()
                .map(Hit::source)
                .filter(java.util.Objects::nonNull)
                .toList();
    }
}
