package org.arones.service;

import java.util.List;

import org.arones.contract.msaccounts.model.AccountResponseDto;

public interface AccountsSerice {

    List<AccountResponseDto> getClientAccounts(Long clientID);
}
