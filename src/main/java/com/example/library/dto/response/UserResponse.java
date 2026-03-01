package com.example.library.dto.response;

import lombok.Data;
import java.time.LocalDate;


@Data
public class UserResponse {
    private Long id;
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private LocalDate memberSince;
    private Boolean isAdmin;
    private Boolean isActive;

}
