package com.example.bankcards.dto;

import com.example.bankcards.util.CardStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.sql.Timestamp;

@Getter
@Setter
public class CardDTO {
    @NotBlank(message = "Номер карты не может быть пустым")
    @Pattern(regexp = "(\\d{4}\\s){3}\\d{4}", message = "Номер карты должен быть в формате XXXX XXXX XXXX XXXX")
    @Size(min = 19, max = 19, message = "Номер карты должен содержать 19 символов")
    @Schema(description = "Number card", example = "1111 1111 1111 1111")
    private String number;
    @NotNull(message = "Информация о владельце обязательна")
    @Valid
    @Schema(description = "Owner this card")
    private UserDTO userDTO;
    @NotNull(message = "Статус карты обязателен")
    @Schema(description = "Status this card", example = "ACTIVE")
    private CardStatus cardStatus;
    @NotNull(message = "Дата активности обязательна")
    @Future(message = "Дата активности должна быть в будущем")
    @Schema(description = "Time active card", example = "2026-01-01T10:00:00")
    private Timestamp activeBefore;
    @NotNull(message = "Баланс обязателен")
    @DecimalMin(value = "0.0", inclusive = true, message = "Баланс не может быть отрицательным")
    @Schema(description = "Balance this card", example = "100.0")
    private BigDecimal balance;

    private String DEBUG_NUMBER;


}
