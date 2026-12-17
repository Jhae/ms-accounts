package org.arones.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.arones.contract.msaccounts.model.AccountResponseDto;
import org.arones.contract.msaccounts.model.AnyAccountResponseDto;
import org.arones.exceptions.AccountNotFoundException;
import org.arones.exceptions.NoneOriginAccountFoundException;
import org.arones.exceptions.NotEnoughBalanceForDebiting;
import org.arones.exceptions.TransferTypeNotSupportedException;
import org.arones.mappers.AccountMapper;
import org.arones.messaging.out.ValidatedBalanceProducer;
import org.arones.model.AccountNtt;
import org.arones.model.GenericAccount;
import org.arones.repository.AccountsRepository;
import org.arones.repository.ExternalAccountRepository;
import org.arones.service.AccountsService;
import org.arones.transfers.events.Currency;
import org.arones.transfers.events.TransferEvent;
import org.arones.transfers.events.TransferEventCommission;


@ApplicationScoped
@Slf4j
public class AccountsSericeImpl implements AccountsService {

    private final AccountsRepository accountsRepository;
    private final ExternalAccountRepository externalAccRepository;
    private final AccountMapper accountMapper;
    private final ValidatedBalanceProducer validatedBalanceProducer;

    public static final BigDecimal SOLES_TO_DOLLARS_RATE = new BigDecimal("3.6");
    public static final BigDecimal DOLLARS_TO_SOLES_RATE = new BigDecimal("3.4");

    @Inject
    public AccountsSericeImpl(
            AccountsRepository accountsRepository,
            AccountMapper accountMapper,
            ExternalAccountRepository externalAccRepository,
            ValidatedBalanceProducer validatedBalanceProducer
    ) {
        this.accountsRepository = accountsRepository;
        this.accountMapper = accountMapper;
        this.externalAccRepository = externalAccRepository;
        this.validatedBalanceProducer = validatedBalanceProducer;
    }

    @Override
    public List<AccountResponseDto> getClientAccounts(Long clientID) {
        log.info("Inicia svc para consultar cuentas de cliente: {}", clientID);

        final List<AccountNtt> clientAccounts = accountsRepository.getAccountsByClientId(clientID);
        log.debug("cantidad de cuentas encontradas: {}", clientAccounts.size());

        log.info("fin clientAccounts: {}", clientAccounts);
        return accountMapper.accNttToResponseDto(clientAccounts);
    }

    @Override
    public AnyAccountResponseDto getAnyAccount(String account) {
        log.info("Inicia svc para consultar cuenta: {}", account);

        if (StringUtils.isBlank(account)) {
            throw new IllegalArgumentException("La cuenta a buscar no debe ser nulo o vacio");
        }

        final String cleanAccount = StringUtils.strip(account);


        log.debug("Se realiza busqueda como cuenta interna");
        final Optional<AnyAccountResponseDto> accountResponseDto =
                accountsRepository.findAccountByNumberOrCCI(cleanAccount)
                    .map(accountNtt -> {
                        final boolean isInternal = true;
                        final AnyAccountResponseDto anyAccResponseDto =
                                accountMapper.accNttToAnyRsDto(accountNtt, isInternal);
                        log.info("fin svc - accountOwnerRsDtoOpt acc interna: {}",
                                anyAccResponseDto);
                        return anyAccResponseDto;
                    });

        if (accountResponseDto.isPresent()) {
            return accountResponseDto.get();
        }

        log.debug("No se encontro como cuenta interna");
        log.debug("Se realiza busqueda como cuenta externa");
        return externalAccRepository.findExternalAccByCCI(cleanAccount)
            .map(externalAccNtt -> {
                final boolean isInternal = false;
                final AnyAccountResponseDto body =
                        accountMapper.externalAccNttToAnyRsDto(externalAccNtt, isInternal);
                log.info("fin svc - accountOwnerRsDtoOpt acc externa: {}", body);
                return body;
            }).orElseThrow(() -> new IllegalArgumentException(
                    String.format("cuenta no encontrada %s", cleanAccount)));

    }

    @Override
    @Transactional
    public void validateBalances(TransferEvent transferEvent) {
        log.info("inicio svc para validar saldos de cuentas - transferEvent: {}", transferEvent);

        final Optional<AccountNtt> originAccNttOpt =
                accountsRepository.findAccByClientIdAndNumberOrCCI(
                        transferEvent.getCliId(), transferEvent.getOriginAccNumber());

        // valida que la cuenta origen sea una cuenta interna del banco
        if (originAccNttOpt.isEmpty()) {
            throw new NoneOriginAccountFoundException(
                    "No se encontro origin account %s en cuentas internas"
                    .formatted(transferEvent.getOriginAccNumber()));
        }
        // valida el monto base
        final AccountNtt originAccNtt = originAccNttOpt.get();

        final Currency originCurr = transferEvent.getOriginAccCurrency();
        final Currency requestedCurrency = transferEvent.getRequestedCurrency();
        final Currency destinyCurr = transferEvent.getDestinyAccCurrency();

        final BigDecimal conversion;
        if (originCurr != requestedCurrency) {
            log.debug("monto a tramsferir requiere conversion para debitar");
            // soles a dolares
            if (originCurr == Currency.PEN && requestedCurrency == Currency.USD) {
                log.debug("conversion Soles a Dolares");
                conversion = transferEvent.getAmount()
                        .divide(SOLES_TO_DOLLARS_RATE, 2, RoundingMode.HALF_UP);
            } else if (originCurr == Currency.USD && requestedCurrency == Currency.PEN) {
                log.debug("conversion Dolares a Soles");
                // dolares a soles
                conversion = transferEvent.getAmount()
                        .multiply(DOLLARS_TO_SOLES_RATE)
                        .setScale (2, RoundingMode.HALF_UP);
            } else {
                conversion = transferEvent.getAmount();
            }
        } else {
            conversion = transferEvent.getAmount();
        }
        log.debug("monto convertido para debitar: {}", conversion);

        // suma de todas las comisiones
        final BigDecimal commissionsTotal = transferEvent.getCommissions().stream()
                .map(TransferEventCommission::getAmount)
                .reduce(BigDecimal::add)
                .orElse(BigDecimal.ZERO);
        log.debug("total a comisisones: {}", commissionsTotal);

        // calculo de monto a debitar
        final BigDecimal totalToDebit = conversion.add(commissionsTotal)
                .setScale(2, RoundingMode.HALF_UP);
        log.debug("total a debitar: {}", totalToDebit);

        // valida si saldo cta origen es suficiente
        if (totalToDebit.compareTo(originAccNtt.getBalance()) == 1 ) {
            throw new NotEnoughBalanceForDebiting(
                    "Cuenta origen [%s] [%s]no tiene saldo suficiente para debitar [%s]"
                    .formatted(transferEvent.getOriginAccNumber(), originAccNtt.getBalance(),
                                totalToDebit));
        }

        final BigDecimal newOriginBalance = originAccNtt.getBalance().subtract(totalToDebit)
                .setScale(2, RoundingMode.HALF_UP);
        // Persisitir el debito
        originAccNtt.setBalance(newOriginBalance);
        accountsRepository.persist(originAccNtt);

        // Registrar abono solo si es cuenta interna del banco
        final GenericAccount genericAccount = getGenericAccount(transferEvent);
        if (genericAccount instanceof AccountNtt destinyAccNtt) {
            final BigDecimal newDestinyBalance =
                    destinyAccNtt.getBalance().add(transferEvent.getAmount());
            newDestinyBalance.setScale(2, RoundingMode.HALF_UP);

            // Persisitir el abono
            destinyAccNtt.setBalance(newDestinyBalance);
            accountsRepository.persist(destinyAccNtt);
        }

        // Publicar evento
        transferEvent.setTotalDebited(totalToDebit);
        validatedBalanceProducer.sendValidatedBalancesEvent(transferEvent);
    }

    private GenericAccount getGenericAccount(TransferEvent transferEvent) {
        return switch (transferEvent.getType()) {
            case PROPIA -> accountsRepository
                        .findByCliIdAndNumber(
                                transferEvent.getCliId(), transferEvent.getDestinyAccount())
                        .orElseThrow(() -> new AccountNotFoundException(
                            "Cta destino Propia [%s] de cliente [%s] no encontrada"
                            .formatted(transferEvent.getDestinyAccount(), transferEvent.getCliId())
                        ));
            case TERCEROS -> accountsRepository
                        .findByCliIdAndNumber(
                                transferEvent.getCliId(), transferEvent.getDestinyAccount())
                        .orElseThrow(() -> new AccountNotFoundException(
                            "Cta detino de Tercero [%s] a cliente [%s] no encontrada"
                            .formatted(transferEvent.getDestinyAccount(), transferEvent.getCliId())
                        ));
            case INTERBANCARIA -> externalAccRepository
                        .findExternalAccByCCI(transferEvent.getDestinyAccount())
                        .orElseThrow(() -> new AccountNotFoundException(
                            "Cta detino de Tercero [%s] a cliente [%s] no encontrada"
                            .formatted(transferEvent.getDestinyAccount(), transferEvent.getCliId())
                        ));
            default -> throw new TransferTypeNotSupportedException(
                            "Tipo de Transferencia [%s] no permitida"
                            .formatted(transferEvent.getType().name()));
        };
    }

    @Override
    @Transactional
    public void compensateValidatedBalances(TransferEvent transferEvent) {
        log.info("inicio svc Compensar validacion saldos de ctas - transferEvent: {}",
                transferEvent);

        final Optional<AccountNtt> originAccNttOpt =
                accountsRepository.findAccByClientIdAndNumberOrCCI(
                        transferEvent.getCliId(), transferEvent.getOriginAccNumber());

        // valida que la cuenta origen sea una cuenta interna del banco
        if (originAccNttOpt.isEmpty()) {
            throw new NoneOriginAccountFoundException(
                    "No se encontro origin account %s en cuentas internas"
                            .formatted(transferEvent.getOriginAccNumber()));
        }

        // Abornar lo debidato en cuenta origen
        final AccountNtt originAccNtt = originAccNttOpt.get();
        final BigDecimal newOriginBalance =
                originAccNtt.getBalance().add(transferEvent.getTotalDebited())
                    .setScale(2, RoundingMode.HALF_UP);

        originAccNtt.setBalance(newOriginBalance);
        accountsRepository.persist(originAccNtt);

        // Restar lo abonado solo si cta destino es del banco
        final GenericAccount genericAccount = getGenericAccount(transferEvent);
        if (genericAccount instanceof AccountNtt desAccountNtt) {
            final BigDecimal newDestinyBalance =
                    desAccountNtt.getBalance().subtract(transferEvent.getAmount())
                    .setScale(2, RoundingMode.HALF_UP);

            desAccountNtt.setBalance(newDestinyBalance);
            accountsRepository.persist(desAccountNtt);
        }

    }
}
