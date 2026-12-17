package org.arones.messaging.out;

import io.smallrye.reactive.messaging.kafka.api.OutgoingKafkaRecordMetadata;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.extern.slf4j.Slf4j;
import org.arones.transfers.events.Status;
import org.arones.transfers.events.TransferEvent;
import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;
import org.eclipse.microprofile.reactive.messaging.Message;

@ApplicationScoped
@Slf4j
public class ValidatedBalanceProducer {

    private final Emitter<TransferEvent> validatedBalancesEventEmitter;

    public ValidatedBalanceProducer(
            @Channel("validated-balance-event-out")
            Emitter<TransferEvent> validatedBalancesEventEmitter
    ) {
        this.validatedBalancesEventEmitter = validatedBalancesEventEmitter;
    }

    public void sendValidatedBalancesEvent(TransferEvent transferEvent) {
        log.info("producer para enviar validated-balance-event - transferEvent: {}", transferEvent);
        final OutgoingKafkaRecordMetadata<String> key = OutgoingKafkaRecordMetadata
            .<String>builder()
            .withKey(transferEvent.getTrx().toString())
            .build();
        log.info("envio de evento");
        validatedBalancesEventEmitter.send(Message.of(transferEvent).addMetadata(key));
        log.info("fin de producer");
    }
    public void sendFailedValidatedBalancesEvent(TransferEvent transferEvent) {
        log.info("producer para enviar fallido validated-balance-event - transferEvent: {}",
                transferEvent);
        transferEvent.setStatus(Status.FAILED);
        sendValidatedBalancesEvent(transferEvent);
    }
}
