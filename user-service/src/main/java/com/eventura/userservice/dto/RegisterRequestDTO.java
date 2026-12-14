package com.eventura.userservice.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RegisterRequestDTO {

    @NotBlank(message = "O nome e obrigatorio")
    private String name;

    @NotBlank(message = "O email e obrigatorio")
    @Email(message = "O email deve ter um formato valido")
    private String email;

    @NotBlank(message = "A palavra-passe e obrigatoria")
    @Size(min = 8, max = 72, message = "A palavra-passe deve ter entre 8 e 72 caracteres")
    private String password;

    public RegisterRequestDTO() {
    }

    public RegisterRequestDTO(String name, String email, String password) {
        this.name = name;
        this.email = email;
        this.password = password;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
