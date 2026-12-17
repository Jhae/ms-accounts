package org.arones.repository;

import java.util.Map;
import java.util.Optional;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import org.arones.model.ExternalAccountNtt;


@ApplicationScoped
public class ExternalAccountRepository implements PanacheRepository<ExternalAccountNtt> {

    public Optional<ExternalAccountNtt> findExternalAccByCCI(String account) {
        return find("select acc from ExternalAccountNtt acc where cci = :account",
                        Map.of("account", account))
                .firstResultOptional();
    }

}
