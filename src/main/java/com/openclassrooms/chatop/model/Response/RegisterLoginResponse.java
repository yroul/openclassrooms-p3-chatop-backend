package com.openclassrooms.chatop.model.Response;

public class RegisterLoginResponse {

    private String token;

    public RegisterLoginResponse(String token) {
        this.token = token;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }
    
}
