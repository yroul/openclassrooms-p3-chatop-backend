package com.openclassrooms.chatop.model.DTO;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Holds the textual fields of a rental multipart request.
 * Its annotations validate the values bound by Spring before the controller
 * calls the rental service.
 */
public class RentalRequestDTO {

    @NotBlank(message = "Name is required")
    private String name;

    @NotNull(message = "Surface is required")
    private Float surface;

    @NotNull(message = "Price is required")
    private Float price;

    @NotBlank(message = "Description is required")
    private String description;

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
}
