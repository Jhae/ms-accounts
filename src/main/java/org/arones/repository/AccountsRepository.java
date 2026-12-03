package org.arones.repository;

import java.util.List;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import org.arones.model.AccountNtt;


@ApplicationScoped
public class AccountsRepository implements PanacheRepository<AccountNtt> {

    public List<AccountNtt> getAccountsByClientId(Long clientId) {
        return list("cliId", clientId);
    }

}
