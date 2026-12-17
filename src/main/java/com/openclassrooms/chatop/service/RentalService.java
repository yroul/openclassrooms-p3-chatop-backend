package com.openclassrooms.chatop.service;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.openclassrooms.chatop.exception.ForbiddenException;
import com.openclassrooms.chatop.exception.ResourceNotFoundException;
import com.openclassrooms.chatop.model.DTO.RentalDTO;
import com.openclassrooms.chatop.model.Rental;
import com.openclassrooms.chatop.model.Response.MessageResponse;
import com.openclassrooms.chatop.model.User;
import com.openclassrooms.chatop.repository.RentalRepository;
import com.openclassrooms.chatop.repository.UserRepository;

@Service
public class RentalService {

    private final RentalRepository rentalRepository;
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;

    public RentalService(
            RentalRepository repo,
            UserRepository userRepository,
            FileStorageService fileStorageService) {
        this.rentalRepository = repo;
        this.userRepository = userRepository;
        this.fileStorageService = fileStorageService;
    }

    public List<RentalDTO> fetchAllRentals() {
        return rentalRepository.findAll().stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    public RentalDTO getRentalById(Integer id) {
        Rental rental = rentalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rental not found with id: " + id));
        return convertToDto(rental);
    }

    public MessageResponse createRental(
            String name,
            Float surface,
            Float price,
            MultipartFile picture,
            String description,
            String ownerSubject) {
        validateRentalFields(name, surface, price, description);

        Integer ownerId = Integer.parseInt(ownerSubject);
        User owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + ownerId));

        String pictureUrl = fileStorageService.storeImage(picture);
        Date now = new Date();

        Rental rental = new Rental();
        rental.setName(name.trim());
        rental.setSurface(surface);
        rental.setPrice(price);
        rental.setPicture(pictureUrl);
        rental.setDescription(description.trim());
        rental.setOwner(owner);
        rental.setCreatedAt(now);
        rental.setUpdatedAt(now);

        rentalRepository.save(rental);
        return new MessageResponse("Rental created !");
    }

    public MessageResponse updateRental(
            Integer id,
            String name,
            Float surface,
            Float price,
            String description,
            String ownerSubject) {
        validateRentalFields(name, surface, price, description);

        Rental rental = rentalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rental not found with id: " + id));

        Integer currentUserId = Integer.parseInt(ownerSubject);
        if (rental.getOwner() == null || !rental.getOwner().getId().equals(currentUserId)) {
            throw new ForbiddenException("You are not allowed to update this rental");
        }

        rental.setName(name.trim());
        rental.setSurface(surface);
        rental.setPrice(price);
        rental.setDescription(description.trim());
        rental.setUpdatedAt(new Date());

        rentalRepository.save(rental);
        return new MessageResponse("Rental updated !");
    }

    private void validateRentalFields(String name, Float surface, Float price, String description) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name is required");
        }
        if (surface == null) {
            throw new IllegalArgumentException("Surface is required");
        }
        if (price == null) {
            throw new IllegalArgumentException("Price is required");
        }
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Description is required");
        }
    }

    private RentalDTO convertToDto(Rental rental) {
        Integer ownerId = rental.getOwner() != null ? rental.getOwner().getId() : null;
        return new RentalDTO(
                rental.getId(),
                rental.getName(),
                rental.getSurface(),
                rental.getPrice(),
                rental.getPicture(),
                rental.getDescription(),
                ownerId,
                rental.getCreatedAt(),
                rental.getUpdatedAt());
    }
}
