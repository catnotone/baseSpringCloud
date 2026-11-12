package org.huangge.aiservice;

import org.junit.jupiter.api.Test;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 验证配置了 api-key（此处为测试占位值，不会发起真实请求）后 ChatClient 能被正常创建并注入。
 */
@SpringBootTest(properties = {
        "spring.cloud.nacos.discovery.enabled=false",
        "spring.cloud.nacos.config.enabled=false",
        "spring.ai.model.chat=openai",
        "spring.ai.openai.api-key=test-placeholder-key"
})
class ChatClientWiringTests {

    @Autowired
    private ChatClient chatClient;

    @Test
    void chatClientIsAvailable() {
        assertThat(chatClient).isNotNull();
    }

}
