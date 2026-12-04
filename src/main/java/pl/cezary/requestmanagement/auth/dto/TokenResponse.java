package pl.cezary.requestmanagement.auth.dto;

public record TokenResponse(String accessToken, String tokenType, long expiresIn) {
}
