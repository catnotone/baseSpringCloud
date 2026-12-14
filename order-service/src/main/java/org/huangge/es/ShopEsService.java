package org.huangge.es;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import co.elastic.clients.elasticsearch._types.Refresh;
import co.elastic.clients.elasticsearch._types.SortOrder;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.elasticsearch.indices.CreateIndexRequest;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.huangge.config.common.BaseRes;
import org.huangge.config.common.util.BeanUtils;
import org.huangge.controller.Res.Shop.ShopRes;
import org.huangge.entity.Shop;
import org.huangge.es.model.ShopDoc;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.StringReader;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 商品与 Elasticsearch 的同步服务：索引维护、文档增删改、按关键字检索。
 *
 * @author huangge
 * @since 2026-11-17
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ShopEsService {

    /** 商品索引名 */
    public static final String INDEX = "shop";

    private static final String DATE_PATTERN = "yyyy-MM-dd HH:mm:ss";

    /**
     * 索引结构与 shop 表字段对应：
     * shop_id 用 keyword（精确匹配/文档ID），shop_name、shop_describtion 用 text（分词检索），
     * shop_price 用 scaled_float 保留两位小数（对应 decimal(10,2)），时间字段用 date。
     */
    private static final String INDEX_MAPPING = """
            {
              "settings": {
                "number_of_shards": 1,
                "number_of_replicas": 0
              },
              "mappings": {
                "properties": {
                  "shop_id": {"type": "keyword"},
                  "shop_name": {
                    "type": "text",
                    "fields": {"keyword": {"type": "keyword", "ignore_above": 256}}
                  },
                  "shop_describtion": {"type": "text"},
                  "shop_price": {"type": "scaled_float", "scaling_factor": 100},
                  "shop_inventory": {"type": "integer"},
                  "up_time": {"type": "date", "format": "yyyy-MM-dd HH:mm:ss||strict_date_optional_time||epoch_millis"},
                  "down_time": {"type": "date", "format": "yyyy-MM-dd HH:mm:ss||strict_date_optional_time||epoch_millis"},
                  "create_time": {"type": "date", "format": "yyyy-MM-dd HH:mm:ss||strict_date_optional_time||epoch_millis"},
                  "update_time": {"type": "date", "format": "yyyy-MM-dd HH:mm:ss||strict_date_optional_time||epoch_millis"},
                  "is_delete": {"type": "integer"}
                }
              }
            }
            """;

    private final ElasticsearchClient elasticsearchClient;

    /**
     * 启动时确保索引存在，索引不存在则按上面的 mapping 创建。
     */
    @PostConstruct
    public void initIndex() {
        try {
            boolean exists = elasticsearchClient.indices().exists(e -> e.index(INDEX)).value();
            if (exists) {
                // 老索引可能没有 is_delete 字段，这里补一次 mapping（新增字段幂等）
                try {
                    elasticsearchClient.indices().putMapping(mapping -> mapping
                            .index(INDEX)
                            .properties("is_delete", property -> property.integer(integer -> integer)));
                } catch (Exception e) {
                    log.warn("Elasticsearch 索引 {} 补充 is_delete 字段失败：{}", INDEX, e.getMessage());
                }
                log.info("Elasticsearch 索引 {} 已存在", INDEX);
                return;
            }
            CreateIndexRequest request = CreateIndexRequest.of(builder -> builder
                    .index(INDEX)
                    .withJson(new StringReader(INDEX_MAPPING)));
            elasticsearchClient.indices().create(request);
            log.info("Elasticsearch 索引 {} 创建成功", INDEX);
        } catch (Exception e) {
            log.warn("Elasticsearch 索引 {} 初始化失败（不影响数据库操作）：{}", INDEX, e.getMessage());
        }
    }

    /**
     * 新增/更新文档，文档ID使用商品ID。
     */
    public void index(Shop shop) {
        if (shop == null || !StringUtils.hasText(shop.getShopId())) {
            return;
        }
        try {
            ShopDoc doc = toDoc(shop);
            elasticsearchClient.index(request -> request
                    .index(INDEX)
                    .id(doc.getShopId())
                    .document(doc)
                    .refresh(Refresh.WaitFor));
            log.info("商品已同步到 Elasticsearch, shopId={}", doc.getShopId());
        } catch (Exception e) {
            log.warn("商品同步到 Elasticsearch 失败, shopId={}：{}", shop.getShopId(), e.getMessage());
        }
    }

    /**
     * 删除文档。
     */
    public void delete(String shopId) {
        if (!StringUtils.hasText(shopId)) {
            return;
        }
        try {
            elasticsearchClient.delete(request -> request
                    .index(INDEX)
                    .id(shopId)
                    .refresh(Refresh.WaitFor));
            log.info("商品已从 Elasticsearch 删除, shopId={}", shopId);
        } catch (Exception e) {
            log.warn("从 Elasticsearch 删除商品失败, shopId={}：{}", shopId, e.getMessage());
        }
    }

    /**
     * 按关键字检索商品名称/描述，关键字为空时返回全部。
     */
    public BaseRes<List<ShopRes>> search(String keyword, Integer pageNum, Integer pageSize) {
        int current = pageNum == null || pageNum < 1 ? 1 : pageNum;
        int size = pageSize == null || pageSize < 1 ? 10 : pageSize;
        try {
            SearchResponse<ShopDoc> response = elasticsearchClient.search(request -> {
                request.index(INDEX)
                        .from((current - 1) * size)
                        .size(size);
                request.query(query -> query.bool(bool -> {
                    if (StringUtils.hasText(keyword)) {
                        bool.must(must -> must.multiMatch(multiMatch -> multiMatch
                                .query(keyword)
                                .fields("shop_name^2", "shop_describtion")));
                    } else {
                        bool.must(must -> must.matchAll(matchAll -> matchAll));
                    }
                    // 软删除过滤：只返回 is_delete = 2（未删除）的文档
                    bool.filter(filter -> filter.term(term -> term.field("is_delete").value(2)));
                    return bool;
                }));
                request.sort(sort -> sort.field(field -> field.field("up_time").order(SortOrder.Desc)));
                return request;
            }, ShopDoc.class);

            List<ShopRes> data = response.hits().hits().stream()
                    .map(Hit::source)
                    .filter(Objects::nonNull)
                    .map(doc -> BeanUtils.convertor(doc, ShopRes.class))
                    .toList();
            long total = response.hits().total() == null ? data.size() : response.hits().total().value();
            Page<ShopRes> page = new Page<>(current, size, total);
            return BaseRes.SuccessLimit(page, data);
        } catch (Exception e) {
            log.warn("从 Elasticsearch 检索商品失败：{}", e.getMessage());
            return BaseRes.Failure("Elasticsearch 检索失败：" + e.getMessage());
        }
    }

    private ShopDoc toDoc(Shop shop) {
        return ShopDoc.builder()
                .shopId(shop.getShopId())
                .shopName(shop.getShopName())
                .shopDescribtion(shop.getShopDescribtion())
                .shopPrice(shop.getShopPrice())
                .shopInventory(shop.getShopInventory())
                .upTime(format(shop.getUpTime()))
                .downTime(format(shop.getDownTime()))
                .createTime(format(shop.getCreateTime()))
                .updateTime(format(shop.getUpdateTime()))
                .isDelete(shop.getIsDelete())
                .build();
    }

    private String format(Date date) {
        return date == null ? null : new SimpleDateFormat(DATE_PATTERN).format(date);
    }
}
