package tamarilt.accountservice.dto.request;

import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CreateAccountRequestDto {

    @NotNull(message = "ID пользователя не может быть пустым")
    private UUID userId;

    @NotBlank(message = "Валюта не может быть пустой")
    private String currency;

    @NotBlank(message = "Тип счёта не может быть пустым")
    private String accountType;
}
