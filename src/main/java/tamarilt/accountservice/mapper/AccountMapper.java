package tamarilt.accountservice.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import tamarilt.accountservice.dto.response.AccountResponseDto;
import tamarilt.accountservice.dto.response.BalanceResponseDto;
import tamarilt.accountservice.dto.response.StatusResponseDto;
import tamarilt.accountservice.entity.Account;

@Mapper(componentModel = "spring")
public interface AccountMapper {

    AccountResponseDto toResponseDto(Account account);

    List<AccountResponseDto> toResponseDtoList(List<Account> accounts);

    @Mapping(target = "accountId", source = "id")
    BalanceResponseDto toBalanceDto(Account account);

    StatusResponseDto toStatusDto(Account account);
}
