package com.msun.ai.advisor;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClientRequest;
import org.springframework.ai.chat.client.ChatClientResponse;
import org.springframework.ai.chat.client.advisor.api.AdvisorChain;
import org.springframework.ai.chat.client.advisor.api.BaseAdvisor;

import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.prompt.Prompt;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
public class MemoryAdvisor implements BaseAdvisor {
    private static Map<String,List<Message>> historyMessage = new HashMap<>();

    @Override
    public String getName() {
        return "MemoryAdvisor";
    }

    @Override
    public ChatClientRequest before(ChatClientRequest chatClientRequest, AdvisorChain advisorChain) {
        //从上下文中获取会话id
        String conversationId = chatClientRequest.context().get("conversationId").toString();
        log.info("conversationId:{}",conversationId);
        //获取之前的记录
        List<Message> messages = historyMessage.get(conversationId);
        if(messages == null){
            messages = new ArrayList<>();
        }
        Prompt oldPrompt = chatClientRequest.prompt();
        messages.addAll(oldPrompt.getInstructions());
        Prompt newPrompt = oldPrompt.mutate().messages(messages).build();
        ChatClientRequest build = chatClientRequest.mutate().prompt(newPrompt).build();
        return build;
    }

    @Override
    public ChatClientResponse after(ChatClientResponse chatClientResponse, AdvisorChain advisorChain) {
        String conversationId = chatClientResponse.context().get("conversationId").toString();
        log.info("conversationId:{}",conversationId);
        //获取之前的记录
        List<Message> messages = historyMessage.get(conversationId);
        if(messages == null){
            messages = new ArrayList<>();
        }
        if (chatClientResponse.chatResponse() != null) {
            messages.add(chatClientResponse.chatResponse().getResult().getOutput());
        }
        historyMessage.put(conversationId,messages);
        return chatClientResponse;
    }

    @Override
    public int getOrder() {
        return 0;
    }

}