package org.arones.mappers;

import java.util.List;

import org.arones.contract.msaccounts.model.AccountResponseDto;
import org.arones.model.AccountNtt;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA)
public interface AccountMapper {

    @Mapping(target = "cliId", ignore = true)
    @Mapping(target = "balance", numberFormat = "0.00")
    AccountResponseDto fromNttToResponseDto(AccountNtt accountNtt);

    List<AccountResponseDto> fromNttToResponseDto(List<AccountNtt> accounts);

}
