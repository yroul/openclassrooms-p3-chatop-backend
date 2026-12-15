package com.openclassrooms.chatop.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.openclassrooms.chatop.model.Rental;
import com.openclassrooms.chatop.repository.RentalRepository;

@Service
public class RentalService {

    private final RentalRepository rentalRepository;

    public RentalService(RentalRepository repo) {
        this.rentalRepository = repo;
    }

    public List<Rental> fetchAllRentals(){
        return rentalRepository.findAll();
    }
    
}
