package com.meubolso.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdatePasswordRequestDTO {

    @NotBlank(message = "Informe a senha atual")
    private String currentPassword;

    @NotBlank(message = "Informe a nova senha")
    @Size(min = 6, message = "A nova senha deve ter pelo menos 6 caracteres")
    private String newPassword;
}
