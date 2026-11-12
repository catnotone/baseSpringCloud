package org.huangge.aiservice.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 大模型调用示例。
 *
 * <p>业务代码中推荐直接注入 ChatClient（由 {@link org.huangge.aiservice.config.ChatClientConfig} 提供）：</p>
 * <pre>
 * private final ChatClient chatClient;
 *
 * public XxxService(ChatClient chatClient) {
 *     this.chatClient = chatClient;
 * }
 *
 * String answer = chatClient.prompt().user("...").call().content();
 * </pre>
 * <p>这里使用 ObjectProvider 是为了在未配置 API Key 时接口仍可访问并给出友好提示，而不是启动失败。</p>
 */
@RestController
@RequestMapping("/ai")
public class AiChatController {

    private final ObjectProvider<ChatClient> chatClientProvider;

    public AiChatController(ObjectProvider<ChatClient> chatClientProvider) {
        this.chatClientProvider = chatClientProvider;
    }

    @GetMapping("/chat")
    public String chat(@RequestParam("prompt") String prompt) {
        ChatClient chatClient = chatClientProvider.getIfAvailable();
        if (chatClient == null) {
            return "AI 未启用：请设置环境变量 AI_API_KEY（以及可选的 AI_BASE_URL/AI_MODEL）后重启 ai-service";
        }
        return chatClient.prompt()
//                .options(OpenAiChatOptions.builder().model("kimi-k3").build())
                .user(prompt)
                .call()
                .content();
    }
}
