package org.arones.service.impl;

import java.util.Optional;

import jakarta.enterprise.context.ApplicationScoped;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.arones.contract.msaccounts.model.AccountOwnerRsDto;
import org.arones.mappers.ClientMapper;
import org.arones.model.ClientNtt;
import org.arones.repository.ClientRepository;
import org.arones.service.ClientService;


@ApplicationScoped
@Slf4j
public class ClientServiceImpl implements ClientService {

    private final ClientRepository clientRepository;
    private final ClientMapper clientMapper;

    public ClientServiceImpl(ClientRepository clientRepository, ClientMapper clientMapper) {
        this.clientRepository = clientRepository;
        this.clientMapper = clientMapper;
    }

    @Override
    public Optional<AccountOwnerRsDto> getClientByAccount(String account) {
        log.info("inicia svc para traer datos cliente de una cuenta: {}", account);

        if (StringUtils.isBlank(account)) {
            throw new IllegalArgumentException("La cuenta de cliente a buscar es nulo o vacio");
        }

        final String cleanAccount = StringUtils.strip(account);
        final Optional<ClientNtt> clientNttOpt;

        if (cleanAccount.length() == 20 ) {
            log.debug("Se realiza busqueda de cliente externo");
             clientNttOpt = clientRepository.findByExternalAccCCI(cleanAccount);
        } else {
            log.info("Se realiza busqueda de cliente interno");
            clientNttOpt = clientRepository.findByAccountNumber(cleanAccount);
        }
        log.info("cliente encontrado: {}", clientNttOpt);

        if (clientNttOpt.isEmpty()) {
            log.warn("Cuenta consultada no esta asociada a un cliente: {}", cleanAccount);
        }

        return clientNttOpt.map(clientNtt -> {
            final AccountOwnerRsDto accOwnerRsDtoOpt =
                    clientMapper.clientNttToAccOwnerRsDto(clientNtt);
            log.info("fin svc - accountOwnerRsDtoOpt: {}", accOwnerRsDtoOpt);
            return accOwnerRsDtoOpt;
        });

    }
}
