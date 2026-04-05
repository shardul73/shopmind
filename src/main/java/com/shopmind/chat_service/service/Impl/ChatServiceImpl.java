package com.shopmind.chat_service.service.Impl;

import com.shopmind.chat_service.constants.AppConstants;
import com.shopmind.chat_service.dto.request.ChatRequestDto;
import com.shopmind.chat_service.dto.response.ChatResponseDto;
import com.shopmind.chat_service.service.ChatService;
import com.shopmind.chat_service.tools.ProductSearchTool;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
public class ChatServiceImpl implements ChatService {

    private final ChatClient chatClient;
    private final Map<String, List<Message>> sessionMemory = new ConcurrentHashMap<>();

    public ChatServiceImpl(ChatClient.Builder builder, ProductSearchTool productSearchTool) {
        this.chatClient = builder
                .defaultTools(productSearchTool)
                .build();
    }

    @Override
    public ChatResponseDto chat(ChatRequestDto request) {
        log.info("Chat request — sessionId: {}, message: {}",
                request.getSessionId(), request.getMessage());

        List<Message> history = sessionMemory.computeIfAbsent(
                request.getSessionId(), id -> {
                    List<Message> messages = new ArrayList<>();
                    messages.add(new SystemMessage(AppConstants.SYSTEM_PROMPT));
                    return messages;
                });

        history.add(new UserMessage(request.getMessage()));

        String aiReply = chatClient.prompt(new Prompt(history))
                .call()
                .content();

        history.add(new AssistantMessage(aiReply));

        log.info("Reply generated for sessionId: {}", request.getSessionId());

        return ChatResponseDto.builder()
                .sessionId(request.getSessionId())
                .reply(aiReply)
                .status("SUCCESS")
                .timestamp(LocalDateTime.now())
                .build();
    }
}