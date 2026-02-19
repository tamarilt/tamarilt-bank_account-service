package tamarilt.accountservice.service.Impl;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.stereotype.Service;

import jakarta.transaction.Transactional;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import tamarilt.accountservice.advice.exception.AccountBlockedException;
import tamarilt.accountservice.advice.exception.AccountNotFoundException;
import tamarilt.accountservice.advice.exception.InsufficientFundsException;
import tamarilt.accountservice.dto.request.CreateAccountRequestDto;
import tamarilt.accountservice.dto.request.MoneyOperationRequestDto;
import tamarilt.accountservice.dto.request.UpdateStatusRequestDto;
import tamarilt.accountservice.dto.response.AccountResponseDto;
import tamarilt.accountservice.dto.response.BalanceResponseDto;
import tamarilt.accountservice.dto.response.StatusResponseDto;
import tamarilt.accountservice.entity.Account;
import tamarilt.accountservice.enums.AccountStatus;
import tamarilt.accountservice.enums.AccountType;
import tamarilt.accountservice.enums.Currency;
import tamarilt.accountservice.mapper.AccountMapper;
import tamarilt.accountservice.repository.AccountRepository;
import tamarilt.accountservice.service.AccountService;
import tamarilt.accountservice.service.EventProducer;

@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final AccountMapper accountMapper;
    private final EventProducer eventProducer;

    @Override
    @Transactional
    public AccountResponseDto createAccount(CreateAccountRequestDto request) {
        Account account = new Account();
        account.setUserId(request.getUserId());
        account.setAccountNumber(generateAccountNumber());
        account.setCurrency(Currency.valueOf(request.getCurrency()));
        account.setAccountType(AccountType.valueOf(request.getAccountType()));
        account.setBalance(BigDecimal.ZERO);
        account.setStatus(AccountStatus.ACTIVE);

        Account savedAccount = accountRepository.save(account);

        eventProducer.sendSuccess("CREATE_ACCOUNT", Map.of(
                "accountId", savedAccount.getId().toString(),
                "userId", savedAccount.getUserId().toString()
        ));

        return accountMapper.toResponseDto(savedAccount);
    }

    @Override
    public AccountResponseDto getAccountById(@NonNull UUID id) {
        Account account = accountRepository.findById(id)
        .orElseThrow(() -> new AccountNotFoundException("Счёт не найден"));

        return accountMapper.toResponseDto(account);
    }

    @Override
    public List<AccountResponseDto> getAccountsByUserId(UUID userId) {
        List<Account> accounts = accountRepository.findByUserId(userId);

        return accountMapper.toResponseDtoList(accounts);
    }

    @Override
    public BalanceResponseDto getBalance(@NonNull UUID id) {
        Account account = accountRepository.findById(id)
        .orElseThrow(() -> new AccountNotFoundException("Счёт не найден"));

        return accountMapper.toBalanceDto(account);
    }

    @Override
    @Transactional
    public StatusResponseDto updateStatus(@NonNull UUID id, UpdateStatusRequestDto request) {
        Account account = accountRepository.findById(id)
        .orElseThrow(() -> new AccountNotFoundException("Счёт не найден"));

        account.setStatus(AccountStatus.valueOf(request.getStatus()));
        Account savedAccount = accountRepository.save(account);

        eventProducer.sendSuccess("UPDATE_ACCOUNT_STATUS", Map.of(
                "accountId", savedAccount.getId().toString(),
                "newStatus", savedAccount.getStatus().name()
        ));

        return accountMapper.toStatusDto(savedAccount);
    }

    @Override
    @Transactional
    public AccountResponseDto debit(@NonNull UUID id, MoneyOperationRequestDto request) {
        try {
            Account account = accountRepository.findById(id)
            .orElseThrow(() -> new AccountNotFoundException("Счёт не найден"));

            if (account.getStatus() == AccountStatus.BLOCKED) {
                throw new AccountBlockedException("Счёт заблокирован");
            }

            if (account.getBalance().compareTo(request.getAmount()) < 0) {
                throw new InsufficientFundsException("Недостаточно средств на счёте");
            }

            account.setBalance(account.getBalance().subtract(request.getAmount()));
            Account savedAccount = accountRepository.save(account);

            eventProducer.sendSuccess("DEBIT_ACCOUNT", Map.of(
                    "accountId", savedAccount.getId().toString(),
                    "amount", request.getAmount().toString()
            ));

            return accountMapper.toResponseDto(savedAccount);
        } catch (AccountNotFoundException | AccountBlockedException | InsufficientFundsException e) {
            eventProducer.sendError("DEBIT_ACCOUNT", Map.of(
                    "accountId", id.toString(),
                    "error", e.getMessage()
            ));
            throw e;
        }
    }

    @Override
    @Transactional
    public AccountResponseDto credit(@NonNull UUID id, MoneyOperationRequestDto request) {
        try {
            Account account = accountRepository.findById(id)
            .orElseThrow(() -> new AccountNotFoundException("Счёт не найден"));

            if (account.getStatus() == AccountStatus.BLOCKED) {
                throw new AccountBlockedException("Счёт заблокирован");
            }

            account.setBalance(account.getBalance().add(request.getAmount()));
            Account savedAccount = accountRepository.save(account);

            eventProducer.sendSuccess("CREDIT_ACCOUNT", Map.of(
                    "accountId", savedAccount.getId().toString(),
                    "amount", request.getAmount().toString()
            ));

            return accountMapper.toResponseDto(savedAccount);
        } catch (AccountNotFoundException | AccountBlockedException e) {
            eventProducer.sendError("CREDIT_ACCOUNT", Map.of(
                    "accountId", id.toString(),
                    "error", e.getMessage()
            ));
            throw e;
        }
    }

    private String generateAccountNumber() {
        return "40817810" + String.format("%012d", Math.abs(UUID.randomUUID().getLeastSignificantBits() % 1000000000000L));
    }
}

