package org.arones.controller;

import java.util.List;
import java.util.Optional;

import io.quarkus.security.Authenticated;
import io.quarkus.security.ForbiddenException;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import org.arones.contract.msaccounts.model.AccountOwnerRsDto;
import org.arones.contract.msaccounts.model.AccountResponseDto;
import org.arones.contract.msaccounts.model.AnyAccountResponseDto;
import org.arones.contract.msaccounts.resources.AccountsResource;
import org.arones.service.AccountsService;
import org.arones.service.ClientService;
import org.eclipse.microprofile.jwt.JsonWebToken;
import org.jboss.resteasy.reactive.RestResponse;

@Slf4j
public class AccountsResourceImpl implements AccountsResource {

    private final AccountsService accountsService;
    private final JsonWebToken jsonWebToken;
    private final ClientService clientService;

    @Inject
    public AccountsResourceImpl(
            AccountsService accountsService,
            JsonWebToken jsonWebToken,
            ClientService clientService
    ) {
       this.accountsService = accountsService;
       this.jsonWebToken = jsonWebToken;
       this.clientService = clientService;
    }

    @Override
    @Authenticated
    public RestResponse<List<AccountResponseDto>> getAccountsByCliId(Long clientId) {
        log.info("Inicia GET para traer cuentas de cliente: {}", clientId);

        final String tokenClientId = jsonWebToken.getClaim("clientId").toString();
        log.debug("tokenClientId: {}", tokenClientId);
        log.debug("path clientId: {}", clientId);

        if ( tokenClientId != null && !String.valueOf(clientId).equals(tokenClientId) ) {
            throw new ForbiddenException("Acceso no permitido");
        }

        return RestResponse.ok(accountsService.getClientAccounts(clientId));
    }

    @Override
    @Authenticated
    public RestResponse<AccountOwnerRsDto> getAccountOwner(String account) {
        log.info("Inicia GET para traer datos de cliente dprpietario de una cuenta: {}", account);
        final Optional<AccountOwnerRsDto> accOwnerResponseDtoOpt =
                clientService.getClientByAccount(account);
        return accOwnerResponseDtoOpt.map(accountOwnerRsDto -> {
            log.info("fin GET - accountOwnerRsDto: {}", accountOwnerRsDto);
            return RestResponse.ok(accountOwnerRsDto);
        }).orElse(RestResponse.status(RestResponse.Status.NOT_FOUND));
    }

    @Override
    public RestResponse<AnyAccountResponseDto> getAnyAccount(String account) {
        log.info("GET para datos de cuenta: {}", account);
        return RestResponse.ok(accountsService.getAnyAccount(account));
    }
}
