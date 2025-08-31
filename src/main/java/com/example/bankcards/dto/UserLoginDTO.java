package com.example.bankcards.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserLoginDTO {
    @NotNull( message = "Логин не может быть пустым")
    @Size(min = 5, message = "Мин длина логина = 5")
    @Schema(description = "Логин пользователя (мин = 5 символов)", example = "login")
    private String login;
    @NotNull( message = "Пароль не может быть пустым")
    @Size(min = 5, message = "Мин длина пароля = 5")
    @Schema(description = "Пароль пользователя (мин = 5 символов)", example = "password")
    private String password;
}
