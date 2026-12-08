package aiproject.dto;

import java.math.BigDecimal;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record ProductRequest(
        @Schema(example = "Keyboard") @NotBlank @Size(max = 100) String name,
        @Schema(example = "1") @NotNull Long categoryId,
        @Schema(example = "49.90") @NotNull @PositiveOrZero @Digits(integer = 10, fraction = 2) BigDecimal price) {}