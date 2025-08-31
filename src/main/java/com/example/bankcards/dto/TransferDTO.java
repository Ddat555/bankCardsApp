package com.example.bankcards.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class TransferDTO {
    @NotNull
    @Pattern(regexp = "(\\d{4}\\s){3}\\d{4}", message = "Номер карты должен быть в формате XXXX XXXX XXXX XXXX")
    @Size(min = 19, max = 19, message = "Номер карты должен содержать 19 символов")
    @Schema(description = "Number card", example = "1111 1111 1111 1111")
    private String numberFrom;
    @NotNull
    @Pattern(regexp = "(\\d{4}\\s){3}\\d{4}", message = "Номер карты должен быть в формате XXXX XXXX XXXX XXXX")
    @Size(min = 19, max = 19, message = "Номер карты должен содержать 19 символов")
    @Schema(description = "Number card", example = "1111 1111 1111 1111")
    private String numberTo;
    @NotNull(message = "Сумма обязательна")
    @DecimalMin(value = "1.0", inclusive = true, message = "Сумма не может быть отрицательной или быть 0")
    @Schema(description = "Сумма перевода", example = "100.0")
    private BigDecimal amount;
}
