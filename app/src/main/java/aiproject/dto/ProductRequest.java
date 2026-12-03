package aiproject.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record ProductRequest(@NotBlank @Size(max = 100) String name,
        @NotBlank @Size(max = 500) String description,
        @NotNull Long categoryId,
        @NotNull @PositiveOrZero @Digits(integer = 10, fraction = 2) BigDecimal price) {

}
