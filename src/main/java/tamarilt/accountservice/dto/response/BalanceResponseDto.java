package tamarilt.accountservice.dto.response;

import java.math.BigDecimal;
import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tamarilt.accountservice.enums.Currency;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO с информацией о балансе счёта")
public class BalanceResponseDto {

    @Schema(description = "ID счёта", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID accountId;

    @Schema(description = "Баланс счёта", example = "15000.50")
    private BigDecimal balance;

    @Schema(description = "Валюта счёта", example = "RUB")
    private Currency currency;
}
