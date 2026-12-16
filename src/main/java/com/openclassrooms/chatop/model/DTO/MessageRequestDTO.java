package com.openclassrooms.chatop.model.DTO;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class MessageRequestDTO {

    @JsonProperty("rental_id")
    @NotNull(message = "rental_id is required")
    private Integer rentalId;

    @JsonProperty("user_id")
    @NotNull(message = "user_id is required")
    private Integer userId;

    @NotBlank(message = "message is required")
    @Size(max = 2000)
    private String message;

    public Integer getRentalId() {
        return rentalId;
    }

    public void setRentalId(Integer rentalId) {
        this.rentalId = rentalId;
    }

    public Integer getUserId() {
        return userId;
    }

    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
