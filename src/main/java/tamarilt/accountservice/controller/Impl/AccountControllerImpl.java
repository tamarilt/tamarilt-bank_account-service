package tamarilt.accountservice.controller.Impl;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import tamarilt.accountservice.controller.AccountController;
import tamarilt.accountservice.dto.request.CreateAccountRequestDto;
import tamarilt.accountservice.dto.request.MoneyOperationRequestDto;
import tamarilt.accountservice.dto.request.UpdateStatusRequestDto;
import tamarilt.accountservice.dto.response.AccountResponseDto;
import tamarilt.accountservice.dto.response.BalanceResponseDto;
import tamarilt.accountservice.dto.response.StatusResponseDto;
import tamarilt.accountservice.service.AccountService;

@RestController
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
public class AccountControllerImpl implements AccountController {

    private final AccountService accountService;

    @Override
    @PostMapping
    public ResponseEntity<AccountResponseDto> createAccount(@Valid @RequestBody CreateAccountRequestDto request) {
        AccountResponseDto response = accountService.createAccount(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Override
    @GetMapping("/{id}")
    public ResponseEntity<AccountResponseDto> getAccountById(@PathVariable UUID id) {
        AccountResponseDto response = accountService.getAccountById(id);
        return ResponseEntity.ok(response);
    }

    @Override
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<AccountResponseDto>> getAccountsByUserId(@PathVariable UUID userId) {
        List<AccountResponseDto> response = accountService.getAccountsByUserId(userId);
        return ResponseEntity.ok(response);
    }

    @Override
    @GetMapping("/{id}/balance")
    public ResponseEntity<BalanceResponseDto> getBalance(@PathVariable UUID id) {
        BalanceResponseDto response = accountService.getBalance(id);
        return ResponseEntity.ok(response);
    }

    @Override
    @PutMapping("/{id}/status")
    public ResponseEntity<StatusResponseDto> updateStatus(@PathVariable UUID id, @Valid @RequestBody UpdateStatusRequestDto request) {
        StatusResponseDto response = accountService.updateStatus(id, request);
        return ResponseEntity.ok(response);
    }

    @Override
    @PostMapping("/internal/{id}/debit")
    public ResponseEntity<AccountResponseDto> debit(@PathVariable UUID id, @Valid @RequestBody MoneyOperationRequestDto request) {
        AccountResponseDto response = accountService.debit(id, request);
        return ResponseEntity.ok(response);
    }

    @Override
    @PostMapping("/internal/{id}/credit")
    public ResponseEntity<AccountResponseDto> credit(@PathVariable UUID id, @Valid @RequestBody MoneyOperationRequestDto request) {
        AccountResponseDto response = accountService.credit(id, request);
        return ResponseEntity.ok(response);
    }
}
