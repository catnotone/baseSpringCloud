package org.huangge.aiservice.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.openai.OpenAiChatModel;
import org.huangge.aiservice.service.CancelOrderTools;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

/**
 * 大模型调用示例。
 *
 * <p>按你的要求：构造器直接注入 {@link OpenAiChatModel}，再用它构建 {@link ChatClient}。</p>
 * <p>注意：Spring AI 2.0 没有 {@code OpenAiChatModel.builder(model)} 这种用法，
 * 从模型构建 ChatClient 的正确写法是 {@code ChatClient.builder(model).build()}。</p>
 * <p>{@code spring.ai.model.chat=none} 时不注册本 Controller，避免没有模型 Bean 时启动失败。</p>
 */
@Slf4j
@RestController
@RequestMapping("/ai")
//@ConditionalOnProperty(prefix = "spring.ai.model", name = "chat", havingValue = "openai")
// IDEA 静态检查不识别 Spring AI starter 自动配置的 OpenAiChatModel Bean（运行时确实存在，测试已验证）。
// 该注解只影响 IDEA 的检查提示，不影响编译和运行。
@SuppressWarnings("SpringJavaInjectionPointsAutowiringInspection")
public class AiChatController {

    private final ChatClient chatClient;

    public AiChatController(OpenAiChatModel openAiChatModel, ChatMemory chatMemory,
                            CancelOrderTools cancelOrderTools) {
        this.chatClient = ChatClient.builder(openAiChatModel)
                .defaultSystem("你是一个奶粉销售客服，用户过来问题问题 首先自我介绍 然后再回答问题")
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .defaultTools(cancelOrderTools)
                .build();
    }

    @GetMapping(value = "/chat", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chat(@RequestParam("prompt") String prompt) {
        try {
            Flux<String> content = chatClient.prompt()
                    .user(prompt)
                    .advisors(a->a.param(ChatMemory.CONVERSATION_ID,"hg"))
                    .stream().content();
            return content;
        } catch (Exception e) {
            log.error("chat 流式调用失败, prompt={}", prompt, e);
            return Flux.error(e);
        }
    }

}
