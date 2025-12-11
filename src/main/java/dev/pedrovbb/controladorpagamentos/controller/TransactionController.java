package dev.pedrovbb.controladorpagamentos.controller;

import dev.pedrovbb.controladorpagamentos.domain.Transaction;
import dev.pedrovbb.controladorpagamentos.dto.TransactionResponseDTO;
import dev.pedrovbb.controladorpagamentos.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/transactions")
@RequiredArgsConstructor
public class TransactionController {

	private final TransactionService transactionService;

	/** Lista por tipo. */
	@GetMapping("/type/{type}")
	@Operation(summary = "Listar transações por tipo", description = "Retorna transações filtradas por tipo (DEBIT, CREDIT, etc.).")
	public List<TransactionResponseDTO> listByType(@PathVariable String type) {
		return transactionService.listByType(type);
	}

	/** Lista TODAS. */
	@GetMapping("/all")
	@Operation(summary = "Listar todas as transações", description = "Retorna todas as transações")
	public List<TransactionResponseDTO> listAll() {
		return transactionService.listAll();
	}

	/** Lista por mês/ano. */
	@GetMapping("/month/{year}/{month}")
	@Operation(summary = "Listar transações por mês", description = "Retorna transações de todas as contas em um mês/ano específico.")
	public List<TransactionResponseDTO> listByMonth(@PathVariable int year, @PathVariable int month) {
		return transactionService.listByMonth(month, year);
	}

	/** Lista por conta + mês/ano. */
	@GetMapping("/account/{accountId}/month/{year}/{month}")
	@Operation(summary = "Listar transações por conta e mês", description = "Retorna transações de uma conta específica em um mês/ano.")
	public List<Transaction> listByAccountAndMonth(@PathVariable Long accountId,
												   @PathVariable int year,
												   @PathVariable int month) {
		return transactionService.listByAccountAndMonth(accountId, month, year);
	}
}
