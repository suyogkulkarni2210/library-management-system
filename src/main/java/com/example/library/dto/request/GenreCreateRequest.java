package com.example.library.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class GenreCreateRequest {

    @NotBlank(message = "Genre name cannot be empty")
    @Size(max = 50, message = "Genre name cannot exceed 50 characters")
    private String name;
}
