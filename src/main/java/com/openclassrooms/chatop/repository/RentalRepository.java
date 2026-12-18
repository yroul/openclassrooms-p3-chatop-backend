package com.openclassrooms.chatop.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.openclassrooms.chatop.model.Rental;

@Repository
public interface RentalRepository extends JpaRepository<Rental, Integer> {

    // Fetch each rental's owner in the same SQL query to avoid the N+1 select on GET /api/rentals.
    @Override
    @Query("select r from Rental r join fetch r.owner")
    List<Rental> findAll();
}
