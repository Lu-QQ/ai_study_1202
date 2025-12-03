package com.msun.ai.controller;

import com.msun.ai.advisor.MemoryAdvisor;
import com.msun.ai.entity.Book;
import org.springframework.ai.chat.client.ChatClient;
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
@RequestMapping("/zhipu")
public class ZhipuController {
    private final ChatClient chatClient;
    private final ChatModel chatModel;

    public ZhipuController(ChatModel chatModel, ChatClient.Builder chatClient) {
        this.chatModel = chatModel;
        this.chatClient = chatClient.build();
    }

    @RequestMapping("/simple")
    public String simple(@RequestParam String message) {
        return chatModel.call(message);
    }

    @RequestMapping("/message")
    public String message(@RequestParam String message) {
        SystemMessage systemMessage = new SystemMessage("你是一个公路车教练");
        UserMessage userMessage = new UserMessage(message);
        return chatModel.call(systemMessage, userMessage);
    }

    @RequestMapping("/stream")
    public Flux<String> stream(@RequestParam String message) {
        SystemMessage systemMessage = new SystemMessage("你是一个公路车教练");
        UserMessage userMessage = new UserMessage(message);
        return chatModel.stream(systemMessage, userMessage);
    }

    @RequestMapping("/chatClient/message")
    public Flux<String> chatClientMessage() {
        SystemMessage systemMessage = new SystemMessage("你是一个公路车教练");
        return chatClient.prompt(new Prompt(systemMessage))
                .user("请推荐一个好书")
                .stream()
                .content();

    }

    @RequestMapping("/chatClient/call")
    public Book chatClientCall(@RequestParam String message) {
        SystemMessage systemMessage = new SystemMessage("你是一个图书推荐官");
        UserMessage userMessage = new UserMessage(message);
        return chatClient.prompt(new Prompt(systemMessage, userMessage))
                .call().entity(Book.class);
    }

    @RequestMapping("/chatClient/memory")
    public String chatClientMemory(@RequestParam String message, @RequestParam String conversationId) {
        return chatClient.prompt().system("你是一个图书推荐官").user(message).advisors(new MemoryAdvisor()).advisors(
                        advisorSpec -> {
                            advisorSpec.param("conversationId", conversationId);
                        }
                )
                .call().content();
    }
}
