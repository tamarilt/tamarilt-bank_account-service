package tamarilt.accountservice.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tamarilt.accountservice.enums.AccountStatus;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "DTO с информацией об обновлённом статусе счёта")
public class StatusResponseDto {

    @Schema(description = "ID счёта", example = "123e4567-e89b-12d3-a456-426614174000")
    private UUID id;

    @Schema(description = "Новый статус счёта", example = "BLOCKED")
    private AccountStatus status;

    @Schema(description = "Дата и время обновления", example = "2026-02-15T14:30:00")
    private LocalDateTime updatedAt;
}
