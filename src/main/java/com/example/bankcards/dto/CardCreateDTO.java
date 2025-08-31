package com.example.bankcards.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.sql.Timestamp;

@Getter
@Setter
public class CardCreateDTO {
    @NotNull(message = "Информация о владельце обязательна")
    @Valid
    @Schema(description = "Owner this card")
    private UserDTO userDTO;
    @NotNull(message = "Дата активности обязательна")
    @Future(message = "Дата активности должна быть в будущем")
    @Schema(description = "Time active card", example = "2026-01-01T10:00:00")
    private Timestamp activeBefore;
}
