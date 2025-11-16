package ru.kofa.stankinhackaton.request;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
public class RegistrationRequest {
    private String username;
    private String email;
    private String password;
    private String confirmPassword;
}
