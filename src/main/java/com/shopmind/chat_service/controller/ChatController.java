package com.shopmind.chat_service.controller;

import com.shopmind.chat_service.constants.AppConstants;
import com.shopmind.chat_service.dto.request.ChatRequestDto;
import com.shopmind.chat_service.dto.response.ChatResponseDto;
import com.shopmind.chat_service.service.ChatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping(AppConstants.CHAT_BASE_URL)
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @PostMapping
    public ResponseEntity<ChatResponseDto> chat(@Valid @RequestBody ChatRequestDto request) {
        log.info("Incoming request — sessionId: {}", request.getSessionId());
        ChatResponseDto response = chatService.chat(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("ShopMind chat-service is running!");
    }
}