package org.huangge.aiservice.config;

import org.huangge.aiservice.service.CancelOrderTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * ChatClient 自动配置。
 *
 * <p>满足以下两个条件时才创建 ChatClient：</p>
 * <ol>
 *     <li>spring.ai.model.chat=openai（即通过 AI_CHAT_PROVIDER 显式启用模型）；</li>
 *     <li>spring.ai.openai.api-key 已配置（例如通过环境变量 AI_API_KEY 注入）。</li>
 * </ol>
 * <p>本地没有真实 key 时条件不成立，ai-service 仍可正常启动，只是 /ai/chat 不可用。</p>
 */
@Configuration
@ConditionalOnProperty(prefix = "spring.ai.model", name = "chat", havingValue = "openai")
public class ChatClientConfig {

    @Bean
    @ConditionalOnProperty(prefix = "spring.ai.openai", name = "api-key")
    public ChatClient chatClient(ChatClient.Builder chatClientBuilder,
                                 CancelOrderTools cancelOrderTools) {
        return chatClientBuilder
                .defaultSystem("你是一个简洁、准确的中文助手。")
                .defaultTools(cancelOrderTools)
                .build();
    }
}
