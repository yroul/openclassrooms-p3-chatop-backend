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

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/messages")
@Tag(name = "Messages")
@SecurityRequirement(name = "bearerAuth")
public class MessageController {

    private final MessageService messageService;

    public MessageController(MessageService messageService) {
        this.messageService = messageService;
    }

    /** Sends a message from the authenticated user to a rental owner. */
    @Operation(summary = "Send a message to a rental owner")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Message sent"),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "404", description = "Rental not found")
    })
    @PostMapping(path = "", consumes = "application/json")
    public MessageResponse sendMessage(
            @Valid @RequestBody MessageRequestDTO request,
            @CurrentSecurityContext(expression = "authentication") Authentication authentication) {
        return this.messageService.sendMessage(request, authentication.getName());
    }
}
