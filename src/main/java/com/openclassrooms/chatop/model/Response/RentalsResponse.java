package com.openclassrooms.chatop.model.Response;

import java.util.List;

import com.openclassrooms.chatop.model.DTO.RentalDTO;

public class RentalsResponse {
    private final List<RentalDTO> rentals;

    public RentalsResponse(List<RentalDTO> rentals) {
        this.rentals = rentals;
    }

    public List<RentalDTO> getRentals() {
        return rentals;
    }
    
}
