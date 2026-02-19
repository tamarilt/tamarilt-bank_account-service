package tamarilt.accountservice.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import tamarilt.accountservice.advice.dto.ErrorResponseDto;
import tamarilt.accountservice.dto.request.CreateAccountRequestDto;
import tamarilt.accountservice.dto.request.MoneyOperationRequestDto;
import tamarilt.accountservice.dto.request.UpdateStatusRequestDto;
import tamarilt.accountservice.dto.response.AccountResponseDto;
import tamarilt.accountservice.dto.response.BalanceResponseDto;
import tamarilt.accountservice.dto.response.StatusResponseDto;

public interface AccountController {

    @Operation(summary = "Создать новый счёт", description = "Создание нового банковского счёта для пользователя")
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "201",
            description = "Счёт успешно создан",
            content = @Content(schema = @Schema(implementation = AccountResponseDto.class))
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Невалидные данные запроса",
            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class))
        )
    })
    ResponseEntity<AccountResponseDto> createAccount(CreateAccountRequestDto request);

    @Operation(summary = "Получить счёт по ID", description = "Получение полной информации о счёте по его идентификатору")
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Информация о счёте",
            content = @Content(schema = @Schema(implementation = AccountResponseDto.class))
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Счёт не найден",
            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class))
        )
    })
    ResponseEntity<AccountResponseDto> getAccountById(UUID id);

    @Operation(summary = "Получить все счета пользователя", description = "Получение списка всех счетов конкретного пользователя")
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Список счетов пользователя"
        )
    })
    ResponseEntity<List<AccountResponseDto>> getAccountsByUserId(UUID userId);

    @Operation(summary = "Получить баланс счёта", description = "Получение текущего баланса и валюты счёта")
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Баланс счёта",
            content = @Content(schema = @Schema(implementation = BalanceResponseDto.class))
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Счёт не найден",
            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class))
        )
    })
    ResponseEntity<BalanceResponseDto> getBalance(UUID id);

    @Operation(summary = "Обновить статус счёта", description = "Блокировка или разблокировка счёта")
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Статус счёта обновлён",
            content = @Content(schema = @Schema(implementation = StatusResponseDto.class))
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Счёт не найден",
            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class))
        )
    })
    ResponseEntity<StatusResponseDto> updateStatus(UUID id, UpdateStatusRequestDto request);

    @Operation(summary = "Списать средства со счёта", description = "Внутренний API для Transaction Service — списание средств")
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Средства успешно списаны",
            content = @Content(schema = @Schema(implementation = AccountResponseDto.class))
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Недостаточно средств",
            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class))
        ),
        @ApiResponse(
            responseCode = "403",
            description = "Счёт заблокирован",
            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class))
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Счёт не найден",
            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class))
        )
    })
    ResponseEntity<AccountResponseDto> debit(UUID id, MoneyOperationRequestDto request);

    @Operation(summary = "Зачислить средства на счёт", description = "Внутренний API для Transaction Service — зачисление средств")
    @ApiResponses(value = {
        @ApiResponse(
            responseCode = "200",
            description = "Средства успешно зачислены",
            content = @Content(schema = @Schema(implementation = AccountResponseDto.class))
        ),
        @ApiResponse(
            responseCode = "403",
            description = "Счёт заблокирован",
            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class))
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Счёт не найден",
            content = @Content(schema = @Schema(implementation = ErrorResponseDto.class))
        )
    })
    ResponseEntity<AccountResponseDto> credit(UUID id, MoneyOperationRequestDto request);
}
