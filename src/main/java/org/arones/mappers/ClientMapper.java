package org.arones.mappers;

import org.arones.contract.msaccounts.model.AccountOwnerRsDto;
import org.arones.model.ClientNtt;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA)
public interface ClientMapper {
    AccountOwnerRsDto clientNttToAccOwnerRsDto(ClientNtt clientNtt);

}
