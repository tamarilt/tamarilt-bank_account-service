package tamarilt.accountservice.service;

import java.util.List;
import java.util.UUID;

import lombok.NonNull;
import tamarilt.accountservice.advice.exception.AccountBlockedException;
import tamarilt.accountservice.advice.exception.AccountNotFoundException;
import tamarilt.accountservice.advice.exception.InsufficientFundsException;
import tamarilt.accountservice.dto.request.CreateAccountRequestDto;
import tamarilt.accountservice.dto.request.MoneyOperationRequestDto;
import tamarilt.accountservice.dto.request.UpdateStatusRequestDto;
import tamarilt.accountservice.dto.response.AccountResponseDto;
import tamarilt.accountservice.dto.response.BalanceResponseDto;
import tamarilt.accountservice.dto.response.StatusResponseDto;

public interface AccountService {

    /**
     * Создаёт новый банковский счёт для пользователя
     *
     * @param request DTO с данными для создания счёта (userId, currency, accountType)
     * @return DTO с полной информацией о созданном счёте
     */
    AccountResponseDto createAccount(CreateAccountRequestDto request);

    /**
     * Получает информацию о счёте по его ID
     *
     * @param id идентификатор счёта
     * @return DTO с полной информацией о счёте
     * @throws AccountNotFoundException если счёт с указанным ID не найден
     */
    AccountResponseDto getAccountById(@NonNull UUID id);

    /**
     * Получает все счета пользователя
     *
     * @param userId идентификатор пользователя
     * @return список DTO с информацией о счетах
     */
    List<AccountResponseDto> getAccountsByUserId(@NonNull UUID userId);

    /**
     * Получает баланс счёта
     *
     * @param id идентификатор счёта
     * @return DTO с балансом и валютой счёта
     * @throws AccountNotFoundException если счёт не найден
     */
    BalanceResponseDto getBalance(@NonNull UUID id);

    /**
     * Обновляет статус счёта (ACTIVE / BLOCKED)
     *
     * @param id идентификатор счёта
     * @param request DTO с новым статусом
     * @return DTO с обновлённым статусом и временем обновления
     * @throws AccountNotFoundException если счёт не найден
     */
    StatusResponseDto updateStatus(@NonNull UUID id, UpdateStatusRequestDto request);

    /**
     * Списывает средства со счёта (внутренний API для Transaction Service)
     *
     * @param id идентификатор счёта
     * @param request DTO с суммой списания
     * @return DTO с обновлённой информацией о счёте
     * @throws AccountNotFoundException если счёт не найден
     * @throws AccountBlockedException если счёт заблокирован
     * @throws InsufficientFundsException если недостаточно средств
     */
    AccountResponseDto debit(@NonNull UUID id, MoneyOperationRequestDto request);

    /**
     * Зачисляет средства на счёт (внутренний API для Transaction Service)
     *
     * @param id идентификатор счёта
     * @param request DTO с суммой зачисления
     * @return DTO с обновлённой информацией о счёте
     * @throws AccountNotFoundException если счёт не найден
     * @throws AccountBlockedException если счёт заблокирован
     */
    AccountResponseDto credit(@NonNull UUID id, MoneyOperationRequestDto request);
}
