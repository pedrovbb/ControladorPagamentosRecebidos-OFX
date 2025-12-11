package dev.pedrovbb.controladorpagamentos.parser;

import com.webcohesion.ofx4j.domain.data.MessageSetType;
import com.webcohesion.ofx4j.domain.data.ResponseEnvelope;
import com.webcohesion.ofx4j.domain.data.banking.BankAccountDetails;
import com.webcohesion.ofx4j.domain.data.banking.BankStatementResponse;
import com.webcohesion.ofx4j.domain.data.banking.BankStatementResponseTransaction;
import com.webcohesion.ofx4j.domain.data.banking.BankingResponseMessageSet;
import com.webcohesion.ofx4j.io.AggregateUnmarshaller;
import dev.pedrovbb.controladorpagamentos.domain.Account;
import dev.pedrovbb.controladorpagamentos.domain.Transaction;
import dev.pedrovbb.controladorpagamentos.domain.TypeTransaction;
import dev.pedrovbb.controladorpagamentos.dto.OfxParseResult;
import org.springframework.stereotype.Component;

import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementacao do parser OFX usando ofx4j (AggregateUnmarshaller).
 * Converte um arquivo OFX em objetos do dominio (Account e Transaction).
 */
@Component
public class OfxParserAdapter {

    /**
     * Faz o parse de um arquivo OFX e retorna os dados de conta e transacoes.
     *
     * @param file caminho do arquivo OFX
     * @return objeto com conta e lista de transacoes
     */
    public OfxParseResult parseOfxFile(Path file) throws Exception {
        try (FileInputStream fis = new FileInputStream(file.toFile()); InputStreamReader reader = new InputStreamReader(fis, StandardCharsets.UTF_8)) {
            // Usa o unmarshaller da ofx4j para converter o arquivo em ResponseEnvelope
            AggregateUnmarshaller<ResponseEnvelope> unmarshaller = new AggregateUnmarshaller<>(ResponseEnvelope.class);

            ResponseEnvelope envelope = unmarshaller.unmarshal(reader);

            // Extrai o bloco de mensagens de banking (extratos)
            BankingResponseMessageSet banking = (BankingResponseMessageSet) envelope.getMessageSet(MessageSetType.banking);
            if (banking == null) {
                return new OfxParseResult(null, List.of());
            }

            return extractFromBankingSet(banking);
        }
    }

    /**
     * Extrai informacoes da conta e transacoes a partir do message set de banking.
     *
     * @param banking objeto de mensagens de banking do OFX
     * @return resultado com conta e lista de transacoes
     */
    private OfxParseResult extractFromBankingSet(BankingResponseMessageSet banking) {
        Account account = null;
        List<Transaction> transactions = new ArrayList<>();

        List<BankStatementResponseTransaction> responses = banking.getStatementResponses();
        if (responses != null) {
            for (BankStatementResponseTransaction resp : responses) {
                BankStatementResponse message = resp.getMessage();
                if (message == null) continue;

                // Mapeia dados da conta apenas uma vez
                if (account == null) {
                    account = mapAccount(message.getAccount());
                }

                // Mapeia todas as transacoes do extrato
                transactions.addAll(mapTransactions(message));
            }
        }
        return new OfxParseResult(account, transactions);
    }

    /**
     * Converte um objeto BankAccountDetails (do OFX) em um objeto Account do dominio.
     *
     * @param details dados da conta extraidos do arquivo OFX
     * @return objeto Account do dominio
     */
    private Account mapAccount(BankAccountDetails details) {
        if (details == null) return null;
        return Account.builder().bankId(details.getBankId()).branch(details.getBranchId()).accountNumber(details.getAccountNumber()).build();
    }

    /**
     * Converte uma lista de transacoes do OFX em objetos Transaction do dominio.
     *
     * @param message resposta contendo as transacoes do extrato bancario
     * @return lista de transacoes convertidas
     */
    private List<Transaction> mapTransactions(BankStatementResponse message) {
        List<Transaction> result = new ArrayList<>();
        if (message.getTransactionList() == null || message.getTransactionList().getTransactions() == null) {
            return result;
        }

        for (com.webcohesion.ofx4j.domain.data.common.Transaction ofxTx : message.getTransactionList().getTransactions()) {

            Transaction tx = new Transaction();
            tx.setOfxTransactionId(ofxTx.getId());
            tx.setAmount(BigDecimal.valueOf(ofxTx.getAmount()));
            if (ofxTx.getDatePosted() != null) {
                tx.setDate(ofxTx.getDatePosted().toInstant()
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate());
            }
            tx.setMemo(ofxTx.getMemo());
            tx.setType(ofxTx.getTransactionType() != null ? TypeTransaction.valueOf(ofxTx.getTransactionType().name()) : null);
            result.add(tx);
        }
        return result;
    }
}