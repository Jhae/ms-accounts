package org.arones.messaging.in;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import org.arones.exceptions.TransferTypeNotSupportedException;
import org.arones.messaging.out.ValidatedBalanceProducer;
import org.arones.service.AccountsService;
import org.arones.transfers.events.TransferEvent;
import org.eclipse.microprofile.reactive.messaging.Incoming;

@ApplicationScoped
@Slf4j
public class ValidateBalanceConsumer {

    private final AccountsService accountsService;
    private final ValidatedBalanceProducer validatedBalanceProducer;

    @Inject
    public ValidateBalanceConsumer(
            AccountsService accountsService,
           ValidatedBalanceProducer validatedBalanceProducer) {
        this.accountsService = accountsService;
        this.validatedBalanceProducer = validatedBalanceProducer;
    }

    @Incoming("validate-balance-cmd-in")
    void handleValidateBalanceCmd(TransferEvent transferEvent) {
        log.info("inicio consumo de evnto validate-balance-cmd transferEvent: {}", transferEvent);

        switch (transferEvent.getStatus()) {
            case PROCESSING -> {
                try {
                    accountsService.validateBalances(transferEvent);
                } catch (Exception exception) {
                    log.error("Error al consumir evento validate-balance-cmd", exception);
                    validatedBalanceProducer.sendFailedValidatedBalancesEvent(transferEvent);
                }
            }
            case FAILED -> accountsService.compensateValidatedBalances(transferEvent);
            default -> throw new TransferTypeNotSupportedException(
                    "Transferencia con estado no esperado:%s"
                    .formatted(transferEvent.getStatus().name()));
        }
    }
}
