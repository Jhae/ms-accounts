package org.arones.repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import org.arones.model.AccountNtt;


@ApplicationScoped
public class AccountsRepository implements PanacheRepository<AccountNtt> {

    public List<AccountNtt> getAccountsByClientId(Long clientId) {
        return list("clientNtt.id", clientId);
    }

    public Optional<AccountNtt> findAccountByNumberOrCCI(String account) {
        return find("select acc from AccountNtt acc where number = :account or cci = :account ",
                    Map.of("account", account))
                .firstResultOptional();
    }
    public Optional<AccountNtt> findAccByClientIdAndNumberOrCCI(Long cliId, String account) {
        return find("""
                            select acc from AccountNtt acc 
                            where cliId = :cliId 
                            and (number = :account or cci = :account)
                            """, Map.of("cliId", cliId, "account", account))
                .firstResultOptional();
    }
    public Optional<AccountNtt>findByCliIdAndNumber(Long cliId, String number) {
        return find("""
                            select acc from AccountNtt acc 
                            where cliId = :cliId 
                            and number = :number
                            """, Map.of("cliId", cliId, "number", number))
                .firstResultOptional();
    }
    public Optional<AccountNtt>findByNotCliIdAndNumber(Long cliId, String number) {
        return find("""
                            select acc from AccountNtt acc 
                            where cliId != :cliId 
                            and number = :number
                            """, Map.of("cliId", cliId, "number", number))
                .firstResultOptional();
    }

}
