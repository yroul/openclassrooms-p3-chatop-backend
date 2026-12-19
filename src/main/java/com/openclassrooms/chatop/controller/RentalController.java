package com.openclassrooms.chatop.controller;

import java.util.List;

import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.CurrentSecurityContext;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.openclassrooms.chatop.model.DTO.RentalCreateRequestDoc;
import com.openclassrooms.chatop.model.DTO.RentalRequestDTO;
import com.openclassrooms.chatop.model.DTO.RentalDTO;
import com.openclassrooms.chatop.model.Response.MessageResponse;
import com.openclassrooms.chatop.model.Response.RentalsResponse;
import com.openclassrooms.chatop.service.RentalService;

import jakarta.validation.Valid;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/rentals")
@Tag(name = "Rentals")
@SecurityRequirement(name = "bearerAuth")
public class RentalController {

    private final RentalService rentalService;

    public RentalController(RentalService rentalService) {
        this.rentalService = rentalService;
    }

    /** Returns all rentals. */
    @Operation(summary = "Fetch all rentals")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "List of rentals"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @GetMapping(path = "")
    public RentalsResponse fetchAllRentals() {
        List<RentalDTO> rentalDTOs = this.rentalService.fetchAllRentals();
        return new RentalsResponse(rentalDTOs);
    }

    /** Returns a single rental by id. */
    @Operation(summary = "Fetch a rental by id")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Rental details"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "404", description = "Rental not found")
    })
    @GetMapping(path = "/{id}")
    public RentalDTO getRentalById(@PathVariable Integer id) {
        return this.rentalService.getRentalById(id);
    }

    /**
     * Creates a new rental with an uploaded picture for the authenticated user.
     * Runtime binding stays on {@link ModelAttribute} plus the separate
     * {@code picture} request parameter, while the OpenAPI schema is declared
     * explicitly through {@link RentalCreateRequestDoc} because springdoc does
     * not merge that file parameter into the inferred DTO schema.
     */
    @Operation(
            summary = "Create a new rental",
            requestBody = @RequestBody(
                    required = true,
                    content = @Content(
                            mediaType = MediaType.MULTIPART_FORM_DATA_VALUE,
                            schema = @Schema(implementation = RentalCreateRequestDoc.class))))
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Rental created"),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @PostMapping(path = "", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public MessageResponse createRental(
            @Valid @ModelAttribute RentalRequestDTO request,
            @RequestParam("picture") MultipartFile picture,
            @CurrentSecurityContext(expression = "authentication") Authentication authentication) {
        return this.rentalService.createRental(
                request,
                picture,
                authentication.getName());
    }

    /**
     * Updates an existing rental owned by the authenticated user.
     * {@link ModelAttribute} binds the multipart text fields into a validated
     * {@link RentalRequestDTO} before the ownership rules are applied.
     */
    @Operation(summary = "Update an existing rental")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Rental updated"),
            @ApiResponse(responseCode = "400", description = "Invalid input"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden"),
            @ApiResponse(responseCode = "404", description = "Rental not found")
    })
    @PutMapping(path = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public MessageResponse updateRental(
            @PathVariable Integer id,
            @Valid @ModelAttribute RentalRequestDTO request,
            @CurrentSecurityContext(expression = "authentication") Authentication authentication) {
        return this.rentalService.updateRental(id, request, authentication.getName());
    }

}
