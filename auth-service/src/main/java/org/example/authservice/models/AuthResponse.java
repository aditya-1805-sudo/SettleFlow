package org.example.authservice.models;

public record AuthResponse(String accessToken,String refreshToken,String tokenType,long expiresIn) {
    public AuthResponse(String accessToken,String refreshToken,String tokenType,long expiresIn){
        this.accessToken=accessToken;
        this.refreshToken=refreshToken;
        this.tokenType=tokenType;
        this.expiresIn=expiresIn;
    }
}
