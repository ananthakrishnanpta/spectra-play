package com.qshop.ecommerce.auth;

import com.qshop.ecommerce.account.AccountResponse;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public final class AuthDtos {

    private AuthDtos() {
    }

    public record RegisterRequest(
            @NotBlank
            @Size(min = 3, max = 20)
            @Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "Use letters, numbers, or underscores")
            String username,
            @NotBlank @Email @Size(max = 120) String email,
            @NotBlank @Size(min = 8, max = 72) String password
    ) {
    }

    public record LoginRequest(
            @NotBlank String login,
            @NotBlank String password
    ) {
    }

    public record AuthResponse(String token, AccountResponse account) {
    }
}
