package com.example.bankcards.dto;


import com.example.bankcards.util.UserType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class UserCreateDTO {
    @NotNull( message = "Логин не может быть пустым")
    @Size(min = 5, message = "Мин длина логина = 5")
    @Schema(description = "Логин пользователя (мин = 5 символов)", example = "login")
    private String login;
    @NotNull( message = "Пароль не может быть пустым")
    @Size(min = 5, message = "Мин длина пароля = 5")
    @Schema(description = "Пароль пользователя (мин = 5 символов)", example = "password")
    private String password;
    @NotNull(message = "Тип пользователя обязателен")
    @Schema(description = "Тип пользователя", example = "USER")
    private UserType userType;
}
