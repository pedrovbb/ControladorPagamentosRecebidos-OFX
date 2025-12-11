package dev.pedrovbb.controladorpagamentos.dto;

import dev.pedrovbb.controladorpagamentos.domain.Account;
import dev.pedrovbb.controladorpagamentos.domain.Transaction;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

/**
 * Resultado do parse de um arquivo OFX: conta + lista de transações.
 */
@Getter @Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OfxParseResult {
    private Account account;
    private List<Transaction> transactions;
}
