package tamarilt.accountservice.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.fasterxml.jackson.databind.ObjectMapper;

import tamarilt.accountservice.advice.exception.AccountBlockedException;
import tamarilt.accountservice.advice.exception.AccountNotFoundException;
import tamarilt.accountservice.advice.exception.InsufficientFundsException;
import tamarilt.accountservice.controller.Impl.AccountControllerImpl;
import tamarilt.accountservice.dto.request.CreateAccountRequestDto;
import tamarilt.accountservice.dto.request.MoneyOperationRequestDto;
import tamarilt.accountservice.dto.request.UpdateStatusRequestDto;
import tamarilt.accountservice.dto.response.AccountResponseDto;
import tamarilt.accountservice.dto.response.BalanceResponseDto;
import tamarilt.accountservice.dto.response.StatusResponseDto;
import tamarilt.accountservice.enums.AccountStatus;
import tamarilt.accountservice.enums.AccountType;
import tamarilt.accountservice.enums.Currency;
import tamarilt.accountservice.service.AccountService;

@WebMvcTest(AccountController.class)
@Import(AccountControllerImpl.class)
class AccountControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AccountService accountService;

    private ObjectMapper objectMapper = new ObjectMapper();

    private UUID accountId;
    private UUID userId;
    private UUID nonExistentId;

    @BeforeEach
    void setUp() {
        accountId = UUID.randomUUID();
        userId = UUID.randomUUID();
        nonExistentId = UUID.randomUUID();
    }

    @Test
    public void testCreateAccountSuccess() throws Exception {
        CreateAccountRequestDto request = new CreateAccountRequestDto(userId, "RUB", "CHECKING");

        AccountResponseDto mockResponse = AccountResponseDto.builder()
            .id(accountId)
            .userId(userId)
            .accountNumber("40817810000000000001")
            .currency(Currency.RUB)
            .accountType(AccountType.CHECKING)
            .balance(BigDecimal.ZERO)
            .status(AccountStatus.ACTIVE)
            .createdAt(LocalDateTime.now())
            .build();

        when(accountService.createAccount(any(CreateAccountRequestDto.class))).thenReturn(mockResponse);

        mockMvc.perform(post("/api/v1/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.userId").value(userId.toString()))
        .andExpect(jsonPath("$.accountNumber").value("40817810000000000001"))
        .andExpect(jsonPath("$.currency").value("RUB"))
        .andExpect(jsonPath("$.balance").value(0));
    }

    @Test
    public void testCreateAccountBadRequestMissingUserId() throws Exception {
        String json = "{\"currency\": \"RUB\", \"accountType\": \"CHECKING\"}";

        mockMvc.perform(post("/api/v1/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message").exists());
    }

    @Test
    public void testCreateAccountBadRequestMissingCurrency() throws Exception {
        String json = "{\"userId\": \"" + userId + "\", \"accountType\": \"CHECKING\"}";

        mockMvc.perform(post("/api/v1/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message").exists());
    }

    @Test
    public void testCreateAccountBadRequestInvalidJson() throws Exception {
        mockMvc.perform(post("/api/v1/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{invalid json"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message").exists());
    }

    @Test
    public void testGetAccountByIdSuccess() throws Exception {
        AccountResponseDto mockResponse = AccountResponseDto.builder()
            .id(accountId)
            .userId(userId)
            .accountNumber("40817810000000000001")
            .currency(Currency.RUB)
            .accountType(AccountType.CHECKING)
            .balance(new BigDecimal("1000.00"))
            .status(AccountStatus.ACTIVE)
            .build();

        when(accountService.getAccountById(accountId)).thenReturn(mockResponse);

        mockMvc.perform(get("/api/v1/accounts/" + accountId))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(accountId.toString()))
        .andExpect(jsonPath("$.accountNumber").value("40817810000000000001"))
        .andExpect(jsonPath("$.balance").value(1000.00));
    }

    @Test
    public void testGetAccountByIdNotFound() throws Exception {
        when(accountService.getAccountById(nonExistentId)).thenThrow(new AccountNotFoundException("Счёт не найден"));

        mockMvc.perform(get("/api/v1/accounts/" + nonExistentId))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.message").value("Счёт не найден"));
    }

    @Test
    public void testGetAccountsByUserIdSuccess() throws Exception {
        UUID accountId2 = UUID.randomUUID();
        AccountResponseDto account1 = AccountResponseDto.builder()
            .id(accountId)
            .userId(userId)
            .accountNumber("40817810000000000001")
            .currency(Currency.RUB)
            .balance(new BigDecimal("1000.00"))
            .build();
        AccountResponseDto account2 = AccountResponseDto.builder()
            .id(accountId2)
            .userId(userId)
            .accountNumber("40817810000000000002")
            .currency(Currency.USD)
            .balance(new BigDecimal("500.00"))
            .build();

        when(accountService.getAccountsByUserId(userId)).thenReturn(List.of(account1, account2));

        mockMvc.perform(get("/api/v1/accounts/user/" + userId))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(2))
        .andExpect(jsonPath("$[0].accountNumber").value("40817810000000000001"))
        .andExpect(jsonPath("$[1].accountNumber").value("40817810000000000002"));
    }

    @Test
    public void testGetAccountsByUserIdEmpty() throws Exception {
        when(accountService.getAccountsByUserId(nonExistentId)).thenReturn(List.of());

        mockMvc.perform(get("/api/v1/accounts/user/" + nonExistentId))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    public void testGetBalanceSuccess() throws Exception {
        BalanceResponseDto mockResponse = BalanceResponseDto.builder()
            .accountId(accountId)
            .balance(new BigDecimal("1000.00"))
            .currency(Currency.RUB)
            .build();

        when(accountService.getBalance(accountId)).thenReturn(mockResponse);

        mockMvc.perform(get("/api/v1/accounts/" + accountId + "/balance"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.accountId").value(accountId.toString()))
        .andExpect(jsonPath("$.balance").value(1000.00))
        .andExpect(jsonPath("$.currency").value("RUB"));
    }

    @Test
    public void testGetBalanceNotFound() throws Exception {
        when(accountService.getBalance(nonExistentId)).thenThrow(new AccountNotFoundException("Счёт не найден"));

        mockMvc.perform(get("/api/v1/accounts/" + nonExistentId + "/balance"))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.message").value("Счёт не найден"));
    }

    @Test
    public void testUpdateStatusSuccess() throws Exception {
        UpdateStatusRequestDto request = new UpdateStatusRequestDto("BLOCKED");

        StatusResponseDto mockResponse = StatusResponseDto.builder()
            .id(accountId)
            .status(AccountStatus.BLOCKED)
            .updatedAt(LocalDateTime.now())
            .build();

        when(accountService.updateStatus(eq(accountId), any(UpdateStatusRequestDto.class))).thenReturn(mockResponse);

        mockMvc.perform(put("/api/v1/accounts/" + accountId + "/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(accountId.toString()))
        .andExpect(jsonPath("$.status").value("BLOCKED"));
    }

    @Test
    public void testUpdateStatusNotFound() throws Exception {
        UpdateStatusRequestDto request = new UpdateStatusRequestDto("BLOCKED");

        when(accountService.updateStatus(eq(nonExistentId), any(UpdateStatusRequestDto.class)))
            .thenThrow(new AccountNotFoundException("Счёт не найден"));

        mockMvc.perform(put("/api/v1/accounts/" + nonExistentId + "/status")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.message").value("Счёт не найден"));
    }

    @Test
    public void testDebitSuccess() throws Exception {
        MoneyOperationRequestDto request = new MoneyOperationRequestDto(new BigDecimal("500.00"));

        AccountResponseDto mockResponse = AccountResponseDto.builder()
            .id(accountId)
            .userId(userId)
            .balance(new BigDecimal("500.00"))
            .status(AccountStatus.ACTIVE)
            .build();

        when(accountService.debit(eq(accountId), any(MoneyOperationRequestDto.class))).thenReturn(mockResponse);

        mockMvc.perform(post("/api/v1/accounts/internal/" + accountId + "/debit")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.balance").value(500.00));
    }

    @Test
    public void testDebitAccountNotFound() throws Exception {
        MoneyOperationRequestDto request = new MoneyOperationRequestDto(new BigDecimal("500.00"));

        when(accountService.debit(eq(nonExistentId), any(MoneyOperationRequestDto.class)))
            .thenThrow(new AccountNotFoundException("Счёт не найден"));

        mockMvc.perform(post("/api/v1/accounts/internal/" + nonExistentId + "/debit")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.message").value("Счёт не найден"));
    }

    @Test
    public void testDebitAccountBlocked() throws Exception {
        MoneyOperationRequestDto request = new MoneyOperationRequestDto(new BigDecimal("500.00"));

        when(accountService.debit(eq(accountId), any(MoneyOperationRequestDto.class)))
            .thenThrow(new AccountBlockedException("Счёт заблокирован"));

        mockMvc.perform(post("/api/v1/accounts/internal/" + accountId + "/debit")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.message").value("Счёт заблокирован"));
    }

    @Test
    public void testDebitInsufficientFunds() throws Exception {
        MoneyOperationRequestDto request = new MoneyOperationRequestDto(new BigDecimal("2000.00"));

        when(accountService.debit(eq(accountId), any(MoneyOperationRequestDto.class)))
            .thenThrow(new InsufficientFundsException("Недостаточно средств на счёте"));

        mockMvc.perform(post("/api/v1/accounts/internal/" + accountId + "/debit")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message").value("Недостаточно средств на счёте"));
    }

    @Test
    public void testCreditSuccess() throws Exception {
        MoneyOperationRequestDto request = new MoneyOperationRequestDto(new BigDecimal("500.00"));

        AccountResponseDto mockResponse = AccountResponseDto.builder()
            .id(accountId)
            .userId(userId)
            .balance(new BigDecimal("1500.00"))
            .status(AccountStatus.ACTIVE)
            .build();

        when(accountService.credit(eq(accountId), any(MoneyOperationRequestDto.class))).thenReturn(mockResponse);

        mockMvc.perform(post("/api/v1/accounts/internal/" + accountId + "/credit")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.balance").value(1500.00));
    }

    @Test
    public void testCreditAccountNotFound() throws Exception {
        MoneyOperationRequestDto request = new MoneyOperationRequestDto(new BigDecimal("500.00"));

        when(accountService.credit(eq(nonExistentId), any(MoneyOperationRequestDto.class)))
            .thenThrow(new AccountNotFoundException("Счёт не найден"));

        mockMvc.perform(post("/api/v1/accounts/internal/" + nonExistentId + "/credit")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.message").value("Счёт не найден"));
    }

    @Test
    public void testCreditAccountBlocked() throws Exception {
        MoneyOperationRequestDto request = new MoneyOperationRequestDto(new BigDecimal("500.00"));

        when(accountService.credit(eq(accountId), any(MoneyOperationRequestDto.class)))
            .thenThrow(new AccountBlockedException("Счёт заблокирован"));

        mockMvc.perform(post("/api/v1/accounts/internal/" + accountId + "/credit")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
        .andExpect(status().isForbidden())
        .andExpect(jsonPath("$.message").value("Счёт заблокирован"));
    }

    @Test
    public void testDebitBadRequestNegativeAmount() throws Exception {
        String json = "{\"amount\": -100}";

        mockMvc.perform(post("/api/v1/accounts/internal/" + accountId + "/debit")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message").exists());
    }

    @Test
    public void testCreditBadRequestNullAmount() throws Exception {
        String json = "{}";

        mockMvc.perform(post("/api/v1/accounts/internal/" + accountId + "/credit")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.message").exists());
    }
}
