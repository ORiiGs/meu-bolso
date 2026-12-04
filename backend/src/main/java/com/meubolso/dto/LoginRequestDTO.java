package com.meubolso.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginRequestDTO {

    @NotBlank(message = "O e-mail é obrigatório")
    private String email;

    @NotBlank(message = "A senha é obrigatória")
    private String password;

    // Tira os espaços do começo e do fim antes da validação.
    public void setEmail(String email) {
        this.email = email == null ? null : email.trim();
    }
}
