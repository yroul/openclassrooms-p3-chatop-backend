package com.openclassrooms.chatop.service;

import java.util.Date;

import org.springframework.stereotype.Service;

import com.openclassrooms.chatop.exception.ResourceNotFoundException;
import com.openclassrooms.chatop.model.DTO.MessageRequestDTO;
import com.openclassrooms.chatop.model.Message;
import com.openclassrooms.chatop.model.Rental;
import com.openclassrooms.chatop.model.Response.MessageResponse;
import com.openclassrooms.chatop.model.User;
import com.openclassrooms.chatop.repository.MessageRepository;
import com.openclassrooms.chatop.repository.RentalRepository;
import com.openclassrooms.chatop.repository.UserRepository;

@Service
public class MessageService {

    private final MessageRepository messageRepository;
    private final RentalRepository rentalRepository;
    private final UserRepository userRepository;

    public MessageService(
            MessageRepository messageRepository,
            RentalRepository rentalRepository,
            UserRepository userRepository) {
        this.messageRepository = messageRepository;
        this.rentalRepository = rentalRepository;
        this.userRepository = userRepository;
    }

    public MessageResponse sendMessage(MessageRequestDTO request, String authenticatedSubject) {
        // Always trust the JWT subject rather than request.getUserId()
        Integer currentUserId = Integer.parseInt(authenticatedSubject);
        User sender = userRepository.findById(currentUserId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + currentUserId));

        Rental rental = rentalRepository.findById(request.getRentalId())
                .orElseThrow(() -> new ResourceNotFoundException("Rental not found with id: " + request.getRentalId()));

        Date now = new Date();
        Message message = new Message();
        message.setRental(rental);
        message.setUser(sender);
        message.setMessage(request.getMessage().trim());
        message.setCreatedAt(now);
        message.setUpdatedAt(now);

        messageRepository.save(message);
        return new MessageResponse("Message send with success");
    }
}
