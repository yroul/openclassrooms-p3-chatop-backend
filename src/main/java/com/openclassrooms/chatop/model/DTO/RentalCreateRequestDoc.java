package com.openclassrooms.chatop.model.DTO;

import org.springframework.web.multipart.MultipartFile;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Documentation-only schema for the POST /api/rentals multipart body.
 * Springdoc does not merge a separate MultipartFile parameter into the schema
 * inferred from @ModelAttribute RentalRequestDTO, and that DTO is shared with
 * PUT, so the create schema is declared explicitly here.
 */
public class RentalCreateRequestDoc {

    @Schema(description = "Rental name", example = "Appartement cosy", requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @Schema(description = "Surface in square meters", example = "45", requiredMode = Schema.RequiredMode.REQUIRED)
    private Float surface;

    @Schema(description = "Monthly price", example = "900", requiredMode = Schema.RequiredMode.REQUIRED)
    private Float price;

    @Schema(description = "Rental description", example = "T2 centre-ville", requiredMode = Schema.RequiredMode.REQUIRED)
    private String description;

    @Schema(description = "Rental picture (JPEG or PNG, max 5 MB)", type = "string", format = "binary", requiredMode = Schema.RequiredMode.REQUIRED)
    private MultipartFile picture;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Float getSurface() {
        return surface;
    }

    public void setSurface(Float surface) {
        this.surface = surface;
    }

    public Float getPrice() {
        return price;
    }

    public void setPrice(Float price) {
        this.price = price;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public MultipartFile getPicture() {
        return picture;
    }

    public void setPicture(MultipartFile picture) {
        this.picture = picture;
    }
}
