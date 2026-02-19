package tamarilt.accountservice.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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
import tamarilt.accountservice.service.Impl.AccountServiceImpl;

@ExtendWith(MockitoExtension.class)
public class AccountServiceTest {
    @Mock
    private AccountRepository accountRepository;

    @Mock
    private AccountMapper accountMapper;

    @Mock
    private EventProducer eventProducer;

    @InjectMocks
    private AccountServiceImpl accountService;

    private UUID accountId;
    private UUID userId;
    private UUID accountId2;
    private UUID nonExistentId;

    @BeforeEach
    void setUp() {
        accountId = UUID.randomUUID();
        userId = UUID.randomUUID();
        accountId2 = UUID.randomUUID();
        nonExistentId = UUID.randomUUID();
    }

    @Test
    void testCreateAccountSuccess() {
        CreateAccountRequestDto request = new CreateAccountRequestDto(userId, "RUB", "CHECKING");

        Account account = new Account();
        account.setId(accountId);
        account.setUserId(userId);
        account.setCurrency(Currency.RUB);
        account.setAccountType(AccountType.CHECKING);
        account.setBalance(BigDecimal.ZERO);
        account.setStatus(AccountStatus.ACTIVE);

        when(accountRepository.save(any(Account.class))).thenReturn(account);
        when(accountMapper.toResponseDto(account)).thenReturn(new AccountResponseDto());

        AccountResponseDto response = accountService.createAccount(request);

        assertNotNull(response);
        verify(accountRepository).save(any(Account.class));
    }

    @Test
    void testGetAccountByIdSuccess() {
        Account account = new Account();
        account.setId(accountId);

        when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));
        when(accountMapper.toResponseDto(account)).thenReturn(new AccountResponseDto());

        AccountResponseDto response = accountService.getAccountById(accountId);

        assertNotNull(response);
    }

    @Test
    void testGetAccountByIdNotFound() {
        when(accountRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        assertThrows(AccountNotFoundException.class, () -> accountService.getAccountById(nonExistentId));
    }

    @Test
    void testGetAccountsByUserIdSuccess() {
        Account account1 = new Account();
        account1.setId(accountId);
        Account account2 = new Account();
        account2.setId(accountId2);
        List<Account> accounts = List.of(account1, account2);

        when(accountRepository.findByUserId(userId)).thenReturn(accounts);
        when(accountMapper.toResponseDtoList(accounts)).thenReturn(List.of(new AccountResponseDto(), new AccountResponseDto()));

        List<AccountResponseDto> response = accountService.getAccountsByUserId(userId);

        assertNotNull(response);
        assertEquals(2, response.size());
    }

    @Test
    void testGetBalanceSuccess() {
        Account account = new Account();
        account.setId(accountId);
        account.setBalance(new BigDecimal("1000.00"));
        account.setCurrency(Currency.RUB);

        when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));
        when(accountMapper.toBalanceDto(account)).thenReturn(BalanceResponseDto.builder()
                .accountId(accountId)
                .balance(new BigDecimal("1000.00"))
                .currency(Currency.RUB)
                .build());

        BalanceResponseDto response = accountService.getBalance(accountId);

        assertNotNull(response);
        assertEquals(new BigDecimal("1000.00"), response.getBalance());
    }

    @Test
    void testGetBalanceNotFound() {
        when(accountRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        assertThrows(AccountNotFoundException.class, () -> accountService.getBalance(nonExistentId));
    }

    @Test
    void testUpdateStatusSuccess() {
        UpdateStatusRequestDto request = new UpdateStatusRequestDto("BLOCKED");
        Account account = new Account();
        account.setId(accountId);
        account.setStatus(AccountStatus.ACTIVE);

        when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));
        when(accountRepository.save(any(Account.class))).thenReturn(account);
        when(accountMapper.toStatusDto(account)).thenReturn(new StatusResponseDto());

        StatusResponseDto response = accountService.updateStatus(accountId, request);

        assertNotNull(response);
        verify(accountRepository).save(any(Account.class));
    }

    @Test
    void testUpdateStatusNotFound() {
        UpdateStatusRequestDto request = new UpdateStatusRequestDto("BLOCKED");

        when(accountRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        assertThrows(AccountNotFoundException.class, () -> accountService.updateStatus(nonExistentId, request));
    }

    @Test
    void testDebitSuccess() {
        MoneyOperationRequestDto request = new MoneyOperationRequestDto(new BigDecimal("500.00"));
        Account account = new Account();
        account.setId(accountId);
        account.setBalance(new BigDecimal("1000.00"));
        account.setStatus(AccountStatus.ACTIVE);

        when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));
        when(accountRepository.save(any(Account.class))).thenReturn(account);
        when(accountMapper.toResponseDto(account)).thenReturn(new AccountResponseDto());

        AccountResponseDto response = accountService.debit(accountId, request);

        assertNotNull(response);
        assertEquals(new BigDecimal("500.00"), account.getBalance());
    }

    @Test
    void testDebitAccountNotFound() {
        MoneyOperationRequestDto request = new MoneyOperationRequestDto(new BigDecimal("500.00"));

        when(accountRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        assertThrows(AccountNotFoundException.class, () -> accountService.debit(nonExistentId, request));
    }

    @Test
    void testDebitAccountBlocked() {
        MoneyOperationRequestDto request = new MoneyOperationRequestDto(new BigDecimal("500.00"));
        Account account = new Account();
        account.setId(accountId);
        account.setBalance(new BigDecimal("1000.00"));
        account.setStatus(AccountStatus.BLOCKED);

        when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));

        assertThrows(AccountBlockedException.class, () -> accountService.debit(accountId, request));
    }

    @Test
    void testDebitInsufficientFunds() {
        MoneyOperationRequestDto request = new MoneyOperationRequestDto(new BigDecimal("2000.00"));
        Account account = new Account();
        account.setId(accountId);
        account.setBalance(new BigDecimal("1000.00"));
        account.setStatus(AccountStatus.ACTIVE);

        when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));

        assertThrows(InsufficientFundsException.class, () -> accountService.debit(accountId, request));
    }

    @Test
    void testCreditSuccess() {
        MoneyOperationRequestDto request = new MoneyOperationRequestDto(new BigDecimal("500.00"));
        Account account = new Account();
        account.setId(accountId);
        account.setBalance(new BigDecimal("1000.00"));
        account.setStatus(AccountStatus.ACTIVE);

        when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));
        when(accountRepository.save(any(Account.class))).thenReturn(account);
        when(accountMapper.toResponseDto(account)).thenReturn(new AccountResponseDto());

        AccountResponseDto response = accountService.credit(accountId, request);

        assertNotNull(response);
        assertEquals(new BigDecimal("1500.00"), account.getBalance());
    }

    @Test
    void testCreditAccountNotFound() {
        MoneyOperationRequestDto request = new MoneyOperationRequestDto(new BigDecimal("500.00"));

        when(accountRepository.findById(nonExistentId)).thenReturn(Optional.empty());

        assertThrows(AccountNotFoundException.class, () -> accountService.credit(nonExistentId, request));
    }

    @Test
    void testCreditAccountBlocked() {
        MoneyOperationRequestDto request = new MoneyOperationRequestDto(new BigDecimal("500.00"));
        Account account = new Account();
        account.setId(accountId);
        account.setBalance(new BigDecimal("1000.00"));
        account.setStatus(AccountStatus.BLOCKED);

        when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));

        assertThrows(AccountBlockedException.class, () -> accountService.credit(accountId, request));
    }
}
