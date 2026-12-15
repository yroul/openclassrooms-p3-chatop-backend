package com.openclassrooms.chatop.controller;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.openclassrooms.chatop.model.DTO.RentalDTO;
import com.openclassrooms.chatop.model.Rental;
import com.openclassrooms.chatop.model.Response.RentalsResponse;
import com.openclassrooms.chatop.service.RentalService;

@RestController
@RequestMapping("/api/rentals")
public class RentalController {

    private final RentalService rentalService;

    public RentalController(RentalService rentalService) {
        this.rentalService = rentalService;
    }

    @GetMapping(path = "")
    public RentalsResponse fetchAllRentals() {
        List<Rental> rentals = this.rentalService.fetchAllRentals();

        List<RentalDTO> rentalDTOs = rentals.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());

        return new RentalsResponse(rentalDTOs);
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
