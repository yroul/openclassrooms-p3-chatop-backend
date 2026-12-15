package com.openclassrooms.chatop.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.openclassrooms.chatop.model.Rental;

@Repository
public interface RentalRepository  extends JpaRepository<Rental,Integer> {
    public List<Rental> findAll();
}
