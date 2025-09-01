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
public class UserUpdateDTO {
    @NotNull( message = "Ид не может быть пустым")
    @Schema(description = "Ид пользователя", example = "b0bab4ce-ba1f-4fa2-9891-9aba60df1ce7")
    private UUID id;
    @Schema(description = "Пароль пользователя (мин = 5 символов)", example = "password")
    @Size(min = 5, message = "Мин длина пароля = 5")
    private String password;
    @NotNull(message = "Тип пользователя обязателен")
    @Schema(description = "Тип пользователя", example = "USER")
    private UserType userType;
}
