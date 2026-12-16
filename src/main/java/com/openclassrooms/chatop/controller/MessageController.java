package com.openclassrooms.chatop.controller;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.CurrentSecurityContext;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.openclassrooms.chatop.model.DTO.MessageRequestDTO;
import com.openclassrooms.chatop.model.Response.MessageResponse;
import com.openclassrooms.chatop.service.MessageService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/messages")
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    @PostMapping(path = "", consumes = "application/json")
    public MessageResponse sendMessage(
            @Valid @RequestBody MessageRequestDTO request,
            @CurrentSecurityContext(expression = "authentication") Authentication authentication) {
        return this.messageService.sendMessage(request, authentication.getName());
    }
}
