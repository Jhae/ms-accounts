package org.arones.service.impl;

import java.util.List;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import org.arones.contract.msaccounts.model.AccountResponseDto;
import org.arones.mappers.AccountMapper;
import org.arones.model.AccountNtt;
import org.arones.repository.AccountsRepository;
import org.arones.service.AccountsSerice;


@ApplicationScoped
@Slf4j
public class AccountsSericeImpl implements AccountsSerice {

    private final AccountsRepository accountsRepository;
    private final AccountMapper accountMapper;

    @Inject
    public AccountsSericeImpl(
            AccountsRepository accountsRepository,
            AccountMapper accountMapper) {
        this.accountsRepository = accountsRepository;
        this.accountMapper = accountMapper;
    }

    @Override
    public List<AccountResponseDto> getClientAccounts(Long clientID) {
        log.info("Inicia llamada a servicio para consultar cuentas de cliente: {}", clientID);

        final List<AccountNtt> clientAccounts = accountsRepository.getAccountsByClientId(clientID);
        log.debug("cantidad de cuentas encontradas: {}", clientAccounts.size());

        log.info("fin clientAccounts: {}", clientAccounts);
        return accountMapper.fromNttToResponseDto(clientAccounts);
    }
}
