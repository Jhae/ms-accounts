package org.arones.repository;
import java.util.Map;
import java.util.Optional;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import org.arones.model.ClientNtt;

@ApplicationScoped
public class ClientRepository implements PanacheRepository<ClientNtt> {
    public Optional<ClientNtt> findByAccountNumber(String account) {
        return find("""
                    select cli from AccountNtt acc
                        join acc.clientNtt cli
                    where acc.number = :account
                    """, Map.of("account", account))
                .firstResultOptional();
    }

    public Optional<ClientNtt> findByExternalAccCCI(String cci) {
        return find("""
                    select cli from ExternalAccountNtt exAcc
                        join exAcc.clientNtt cli
                    where exAcc.cci = :cci
                    """, Map.of("cci", cci))
                .firstResultOptional();
    }
}
