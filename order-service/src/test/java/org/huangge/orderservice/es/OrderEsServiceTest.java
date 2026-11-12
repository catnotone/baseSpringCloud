package org.huangge.orderservice.es;

import co.elastic.clients.elasticsearch.ElasticsearchClient;
import org.elasticsearch.client.RestClient;
import org.huangge.orderservice.es.model.OrderDoc;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Elasticsearch CRUD 集成测试。
 * ES 未启动时通过 {@link Assumptions#abort} 自动跳过，保证无 ES 环境下 mvn test 依然通过。
 * 可通过 -Des.uri=http://host:port 覆盖连接地址。
 */
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class OrderEsServiceTest {

    private static RestClient restClient;
    private static ElasticsearchClient client;
    private static OrderEsService service;
    private static boolean esAvailable;
    private static String esUri;

    @BeforeAll
    static void setUpAll() throws IOException {
        esUri = System.getProperty("es.uri", "http://localhost:9200");
        EsProperties properties = new EsProperties();
        properties.setUri(esUri);
        properties.setConnectTimeout(2000);
        properties.setSocketTimeout(3000);

        ElasticsearchConfig config = new ElasticsearchConfig();
        restClient = config.elasticsearchRestClient(properties);
        client = config.elasticsearchClient(restClient);

        try {
            client.info();
            esAvailable = true;
        } catch (Exception e) {
            esAvailable = false;
        }
        service = new OrderEsService(client);
    }

    /** ES 不可达时逐个跳过用例，构建仍为 SUCCESS */
    @BeforeEach
    void requireElasticsearch() {
        Assumptions.assumeTrue(esAvailable, "Elasticsearch 未启动（" + esUri + "），跳过 ES CRUD 测试");
    }

    @AfterAll
    static void tearDownAll() throws IOException {
        if (client != null) {
            try {
                service.deleteIndex();
            } catch (Exception ignored) {
                // 清理失败不影响测试结论
            }
        }
        if (restClient != null) {
            restClient.close();
        }
    }

    @Test
    @Order(1)
    void createIndex() throws IOException {
        service.deleteIndex();
        assertTrue(service.createIndexIfNotExists(), "索引应被创建");
        assertTrue(service.indexExists(), "索引应存在");
        System.out.println("[ES-TEST] index " + OrderEsService.INDEX_NAME + " created");
    }

    @Test
    @Order(2)
    void writeDocuments() throws IOException {
        int loaded = service.loadSampleData();
        assertEquals(6, loaded, "应灌入 6 条测试数据");
        assertEquals(6, service.count(), "索引中文档数应为 6");
        System.out.println("[ES-TEST] loaded " + loaded + " sample orders");
    }

    @Test
    @Order(3)
    void getById() throws IOException {
        OrderDoc doc = service.getById("ORD-1001");
        assertNotNull(doc, "ORD-1001 应存在");
        assertEquals("无线蓝牙耳机", doc.getName());
        assertEquals(399.00, doc.getAmount(), 0.001);
        assertEquals("PAID", doc.getStatus());
        System.out.println("[ES-TEST] getById ORD-1001 -> " + doc);
    }

    @Test
    @Order(4)
    void updateDocument() throws IOException {
        OrderDoc doc = service.update("ORD-1003", null, 159.00, "PAID");
        assertNotNull(doc, "ORD-1003 应存在");
        assertEquals("PAID", doc.getStatus(), "状态应更新为 PAID");
        assertEquals(159.00, doc.getAmount(), 0.001, "金额应更新为 159");
        System.out.println("[ES-TEST] update ORD-1003 -> " + doc);
    }

    @Test
    @Order(5)
    void searchByStatusWithPagingAndSort() throws IOException {
        List<OrderDoc> paid = service.searchByStatus("PAID", 0, 10);
        assertEquals(4, paid.size(), "PAID 订单应为 4 条（1001/1002/1003/1006）");

        List<OrderDoc> firstPage = service.searchByStatus("PAID", 0, 2);
        assertEquals(2, firstPage.size(), "分页 size=2 应返回 2 条");
        assertEquals(2399.00, firstPage.get(0).getAmount(), 0.001, "金额倒序第一条应为 2399");
        assertEquals(599.00, firstPage.get(1).getAmount(), 0.001, "金额倒序第二条应为 599");
        System.out.println("[ES-TEST] term query status=PAID page0/size2 -> " + firstPage);
    }

    @Test
    @Order(6)
    void searchByName() throws IOException {
        List<OrderDoc> hits = service.searchByName("耳机", 0, 10);
        assertEquals(1, hits.size(), "match 查询“耳机”应命中 1 条");
        assertEquals("ORD-1001", hits.get(0).getOrderId());
        System.out.println("[ES-TEST] match query name=耳机 -> " + hits);
    }

    @Test
    @Order(7)
    void deleteDocument() throws IOException {
        assertTrue(service.deleteById("ORD-1005"), "ORD-1005 应被删除");
        assertNull(service.getById("ORD-1005"), "删除后按 id 查询应为 null");
        assertEquals(5, service.count(), "删除后文档数应为 5");
        System.out.println("[ES-TEST] deleted ORD-1005, remaining=" + service.count());
    }
}
