package com.openclassrooms.chatop.controller;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.openclassrooms.chatop.model.DTO.RentalDTO;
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
        List<RentalDTO> rentalDTOs = this.rentalService.fetchAllRentals();
        return new RentalsResponse(rentalDTOs);
    }

    @GetMapping(path = "/{id}")
    public RentalDTO getRentalById(@PathVariable Integer id) {
        return this.rentalService.getRentalById(id);
    }

}
