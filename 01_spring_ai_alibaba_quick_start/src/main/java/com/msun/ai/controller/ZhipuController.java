package com.msun.ai.controller;

import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.zhipuai.ZhiPuAiChatOptions;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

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

    private final ChatModel chatModel;
    public ZhipuController(ChatModel chatModel) {
        this.chatModel = chatModel;
    }
    @RequestMapping("/simple")
    public String simple(@RequestParam String message) {
        return chatModel.call(message);
    }
    @RequestMapping("/message")
    public String message(@RequestParam String message) {
        SystemMessage systemMessage = new SystemMessage("你是一个公路车教练");
        UserMessage userMessage = new UserMessage(message);
        ZhiPuAiChatOptions.builder();
        return chatModel.call(systemMessage, userMessage);
    }
}
