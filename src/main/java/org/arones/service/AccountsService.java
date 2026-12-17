package org.arones.service;

import java.util.List;

import org.arones.contract.msaccounts.model.AccountResponseDto;
import org.arones.contract.msaccounts.model.AnyAccountResponseDto;
import org.arones.transfers.events.TransferEvent;

public interface AccountsService {

    List<AccountResponseDto> getClientAccounts(Long clientID);
    AnyAccountResponseDto getAnyAccount(String account);

    void validateBalances(TransferEvent transferEvent);
    void compensateValidatedBalances(TransferEvent transferEvent);

}
