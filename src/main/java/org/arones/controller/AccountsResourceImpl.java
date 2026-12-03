package org.arones.controller;

import java.util.List;

import io.quarkus.security.ForbiddenException;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import org.arones.contract.msaccounts.model.AccountResponseDto;
import org.arones.contract.msaccounts.resources.AccountsResource;
import org.arones.service.AccountsSerice;
import org.eclipse.microprofile.jwt.JsonWebToken;
import org.jboss.resteasy.reactive.RestResponse;

@Slf4j
public class AccountsResourceImpl implements AccountsResource {

    private final AccountsSerice accountsSerice;
    private final JsonWebToken jsonWebToken;

    @Inject
    public AccountsResourceImpl(
            AccountsSerice accountsSerice,
            JsonWebToken jsonWebToken
    ) {
       this.accountsSerice = accountsSerice;
       this.jsonWebToken = jsonWebToken;
    }

    @Override
    public RestResponse<List<AccountResponseDto>> getAccountsByCliId(Long clientId) {
        log.info("Inicia GET para traer cuentas de cliente: {}", clientId);

        final String tokenClientId = jsonWebToken.getClaim("clientId").toString();
        log.debug("tokenClientId: {}", tokenClientId);
        log.debug("path clientId: {}", clientId);

        if ( tokenClientId != null && !String.valueOf(clientId).equals(tokenClientId) ) {
            throw new ForbiddenException("Acceso no permitido");
        }

        return RestResponse.ok(accountsSerice.getClientAccounts(clientId));
    }
}
