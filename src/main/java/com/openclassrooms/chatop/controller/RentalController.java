package com.openclassrooms.chatop.controller;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.CurrentSecurityContext;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.openclassrooms.chatop.model.DTO.RentalDTO;
import com.openclassrooms.chatop.model.Response.MessageResponse;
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

    @PostMapping(path = "", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public MessageResponse createRental(
            @RequestParam("name") String name,
            @RequestParam("surface") Float surface,
            @RequestParam("price") Float price,
            @RequestParam("picture") MultipartFile picture,
            @RequestParam("description") String description,
            @CurrentSecurityContext(expression = "authentication") Authentication authentication) {
        return this.rentalService.createRental(
                name,
                surface,
                price,
                picture,
                description,
                authentication.getName());
    }

    @PutMapping(path = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public MessageResponse updateRental(
            @PathVariable Integer id,
            @RequestParam("name") String name,
            @RequestParam("surface") Float surface,
            @RequestParam("price") Float price,
            @RequestParam("description") String description) {
        return this.rentalService.updateRental(id, name, surface, price, description);
    }

}
