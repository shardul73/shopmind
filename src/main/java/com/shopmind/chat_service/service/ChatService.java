package com.shopmind.chat_service.service;

import com.shopmind.chat_service.dto.request.ChatRequestDto;
import com.shopmind.chat_service.dto.response.ChatResponseDto;

public interface ChatService {
    ChatResponseDto chat(ChatRequestDto request);
}