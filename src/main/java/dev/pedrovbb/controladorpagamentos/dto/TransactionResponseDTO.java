package dev.pedrovbb.controladorpagamentos.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class TransactionResponseDTO {
	private LocalDate date;
	private BigDecimal amount;

	// Referencia o Cliente na forma simplificada (sem atributo transacao)
	private ClienteSimplificadoDTO cliente;
}