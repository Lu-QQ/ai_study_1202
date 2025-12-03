package com.msun.ai.controller;

import com.msun.ai.advisor.MemoryAdvisor;
import com.msun.ai.entity.Book;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

/**
 * @author luqianqi
 * @title: ZhipuController
 * @projectName ai_study_1202
 * @description: TODO
 * @date 2025/12/216:53
 */
@RestController
@RequestMapping("/memory")
public class ZhipuMemoryController {
    private final ChatClient chatClient;

    public ZhipuMemoryController( ChatClient.Builder chatClient) {
        MessageChatMemoryAdvisor messageChatMemoryAdvisor =
                MessageChatMemoryAdvisor.builder(MessageWindowChatMemory.builder().build()).build();
        this.chatClient = chatClient.defaultAdvisors(messageChatMemoryAdvisor).build();
    }

    @RequestMapping("/chatClient/memory")
    public String chatClientMemory(@RequestParam String message, @RequestParam String conversationId) {
        return chatClient.prompt().system("你是一个图书推荐官").user(message).advisors().advisors(
                        advisorSpec -> {
                            advisorSpec.param("chat_memory_conversation_id", conversationId);
                        }
                )
                .call().content();
    }
}
