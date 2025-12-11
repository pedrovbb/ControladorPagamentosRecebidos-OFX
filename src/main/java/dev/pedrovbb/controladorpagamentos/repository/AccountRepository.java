package dev.pedrovbb.controladorpagamentos.repository;

import dev.pedrovbb.controladorpagamentos.domain.Account;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {
    Optional<Account> findByBankIdAndBranchAndAccountNumber(String bankId, String branch, String accountNumber);
}
