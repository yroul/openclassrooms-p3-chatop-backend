package com.openclassrooms.chatop.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.openclassrooms.chatop.exception.ResourceNotFoundException;
import com.openclassrooms.chatop.model.DTO.RentalDTO;
import com.openclassrooms.chatop.model.Rental;
import com.openclassrooms.chatop.repository.RentalRepository;

@Service
public class RentalService {

    private final RentalRepository rentalRepository;

    public RentalService(RentalRepository repo) {
        this.rentalRepository = repo;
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
