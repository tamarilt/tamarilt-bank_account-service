package tamarilt.accountservice.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tamarilt.accountservice.enums.AccountStatus;
import tamarilt.accountservice.enums.AccountType;
import tamarilt.accountservice.enums.Currency;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO с полной информацией о счёте")
public class AccountResponseDto {

    @Schema(description = "Уникальный идентификатор счёта", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID id;

    @Schema(description = "ID владельца счёта", example = "123e4567-e89b-12d3-a456-426614174001")
    private UUID userId;

    @Schema(description = "Номер счёта", example = "40817810000000000001")
    private String accountNumber;

    @Schema(description = "Валюта счёта", example = "RUB")
    private Currency currency;

    @Schema(description = "Тип счёта", example = "CHECKING")
    private AccountType accountType;

    @Schema(description = "Баланс счёта", example = "15000.50")
    private BigDecimal balance;

    @Schema(description = "Статус счёта", example = "ACTIVE")
    private AccountStatus status;

    @Schema(description = "Дата и время создания счёта", example = "2026-02-15T12:30:00")
    private LocalDateTime createdAt;
}
