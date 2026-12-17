package org.arones.mappers;

import java.util.List;

import org.arones.contract.msaccounts.model.AccountResponseDto;
import org.arones.contract.msaccounts.model.AnyAccountResponseDto;
import org.arones.model.AccountNtt;
import org.arones.model.ExternalAccountNtt;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA)
public interface AccountMapper {

    @Mapping(target = "cliId", ignore = true)
    @Mapping(target = "balance", numberFormat = "0.00")
    AccountResponseDto accNttToResponseDto(AccountNtt accountNtt);
    List<AccountResponseDto> accNttToResponseDto(List<AccountNtt> accounts);

    @Mapping(source = "internal", target = "internal")
    AnyAccountResponseDto accNttToAnyRsDto( AccountNtt accountNtt, boolean internal);
    @Mapping(source = "internal", target = "internal")
    AnyAccountResponseDto externalAccNttToAnyRsDto( ExternalAccountNtt externalAccountNtt,
                                                    boolean internal);

}
