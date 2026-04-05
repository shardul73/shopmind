package com.shopmind.chat_service.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ChatRequestDto {

    @NotBlank(message = "sessionId must not be blank")
    private String sessionId;

    @NotBlank(message = "message must not be blank")
    private String message;
}