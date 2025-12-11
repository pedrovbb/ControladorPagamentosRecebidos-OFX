package dev.pedrovbb.controladorpagamentos.service;

import dev.pedrovbb.controladorpagamentos.domain.Cliente;
import dev.pedrovbb.controladorpagamentos.domain.Transaction;
import dev.pedrovbb.controladorpagamentos.domain.TypeTransaction;
import dev.pedrovbb.controladorpagamentos.dto.DadosMensaisClienteDTO;
import dev.pedrovbb.controladorpagamentos.dto.TransactionResponseDTO;
import dev.pedrovbb.controladorpagamentos.dto.mapstruct.TransactionMapper;
import dev.pedrovbb.controladorpagamentos.repository.TransactionRepository;
import dev.pedrovbb.controladorpagamentos.utils.MyStringUtils;
import dev.pedrovbb.controladorpagamentos.utils.PrePersisteValidationUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Regras de negócio para transações.
 */
@Service
@RequiredArgsConstructor
public class TransactionService {

	private final TransactionRepository transactionRepository;
	private final ClienteService clienteService;
	private final TransactionMapper transactionMapper;

	/**
	 * Salva a transação apenas se ainda não existir para a mesma conta + ofxTransactionId.
	 */
	public void saveIfNotExists(Transaction transaction) {
		if (transaction.getAccount() == null) {
			throw new IllegalArgumentException("Transação sem conta associada.");
		}
		// Filtra por transferencia recebida e cria Cliente
		if (isTransferReceived(transaction)) {
			if (transacaoNaoExiste(transaction)) {
				Cliente clienteExtraido = extractClienteFromMemo(transaction.getMemo());
				if (clienteExtraido != null) {
					Cliente cliente = clienteService.findByCpfOrCreate(clienteExtraido);
					transaction.setCliente(cliente);
				}

				transactionRepository.save(transaction);
			}
		}
	}

	private boolean transacaoNaoExiste(Transaction tx) {
		return transactionRepository.findByAccountIdAndOfxTransactionId(
				tx.getAccount().getId(),
				tx.getOfxTransactionId())
			.isEmpty();
	}

	private boolean isTransferReceived(Transaction tx) {
		return tx.getType() != null
			&& tx.getType().equals(TypeTransaction.CREDIT)
			&& tx.getMemo() != null
			&& tx.getMemo().toUpperCase().contains("RECEBIDA");
	}

	private Cliente extractClienteFromMemo(String memo) {
		if (memo == null) return null;

		// Expressao regular para capturar nome e CPF
		Pattern pattern = Pattern.compile("^[^-]*-\\s*([^-\\n]+?)\\s*-\\s*([•.0-9-]+)\\s*-", Pattern.CASE_INSENSITIVE);

		Matcher matcher = pattern.matcher(memo);
		if (matcher.find()) {
			String nome = MyStringUtils.formatarNomeProprio(matcher.group(1));
			String cpf = PrePersisteValidationUtils.validaERetornaApenasNumerosCpfCnpj(matcher.group(2).replace("•", "x").trim(), true); // substitui mascara por 'x'
			return Cliente.builder()
				.nomePagador(nome)
				.cpfPagador(cpf)
				.build();
		}

		return null;
	}

	/**
	 * Lista transações por tipo (case-insensitive).
	 */
	public List<TransactionResponseDTO> listByType(String type) {
		return transactionMapper.toTransactionResponseDTOList(transactionRepository.findByType(TypeTransaction.valueOf(type)));
	}

	public List<TransactionResponseDTO> listAll() {
		return transactionMapper.toTransactionResponseDTOList(transactionRepository.findAll());
	}

	/**
	 * Lista transações do mês/ano informados (todas as contas).
	 */
	public List<TransactionResponseDTO> listByMonth(int month, int year) {
		return transactionMapper.toTransactionResponseDTOList(transactionRepository.findByMonthAndYear(month, year));
	}

	/**
	 * Lista transações de um mês específico para uma conta.
	 */
	public List<Transaction> listByAccountAndMonth(Long accountId, int month, int year) {
		YearMonth ym = YearMonth.of(year, month);
		LocalDate start = ym.atDay(1);
		LocalDate end = ym.atEndOfMonth();
		return transactionRepository.findByAccountIdAndDateBetween(accountId, start, end);
	}

	public void deleteAll() {
		transactionRepository.deleteAll();
	}

	public List<DadosMensaisClienteDTO> buscarSomatorioMensalPorCliente() {
		return transactionRepository.findSumAmountGroupedByClienteAndMonth();
	}
}
