package org.arones.service;
import java.util.Optional;

import org.arones.contract.msaccounts.model.AccountOwnerRsDto;


public interface ClientService {

    Optional<AccountOwnerRsDto> getClientByAccount(String account);
}
