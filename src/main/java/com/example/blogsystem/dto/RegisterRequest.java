package com.example.blogsystem.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RegisterRequest {

    @NotBlank(message = "username is required")
    @Size(min = 3, max = 50, message = "username length must be 3 to 50")
    private String username;

    @NotBlank(message = "email is required")
    @Email(message = "email format is invalid")
    @Size(max = 100, message = "email length must be less than 100")
    private String email;

    @NotBlank(message = "password is required")
    @Size(min = 6, max = 100, message = "password length must be 6 to 100")
    private String password;
}
