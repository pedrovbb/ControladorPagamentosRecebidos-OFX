package dev.pedrovbb.controladorpagamentos.service;

import dev.pedrovbb.controladorpagamentos.domain.Account;
import dev.pedrovbb.controladorpagamentos.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Regras de negócio relacionadas a contas.
 */
@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accRepo;

    /** Retorna conta existente ou cria uma nova, garantindo unicidade por (bankId, branch, accountNumber). */
    public Account findOrCreateAccount(Account parsedAcc) {
        return accRepo.findByBankIdAndBranchAndAccountNumber(
                parsedAcc.getBankId(), parsedAcc.getBranch(), parsedAcc.getAccountNumber())
                .orElseGet(() -> accRepo.save(parsedAcc));
    }

    /** Lista todas as contas cadastradas. */
    public List<Account> listAccounts() {
        return accRepo.findAll();
    }

    public void deleteAll() {
        accRepo.deleteAll();
    }

}
