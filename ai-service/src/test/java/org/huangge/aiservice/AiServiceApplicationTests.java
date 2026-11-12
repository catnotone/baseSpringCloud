package org.huangge.aiservice;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * 验证在未配置 AI_API_KEY、未启动 Nacos、未启动 Redis 的情况下上下文可以正常加载。
 */
@SpringBootTest(properties = {
        "spring.cloud.nacos.discovery.enabled=false",
        "spring.cloud.nacos.config.enabled=false",
        "spring.ai.model.chat=none"
})
class AiServiceApplicationTests {

    @Test
    void contextLoads() {
    }

}
