package dev.pedrovbb.controladorpagamentos.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class TransactionSimplificadaDTO {
	private LocalDate date;
	private BigDecimal amount;

	// Nao tem referencia ao Cliente! Quebra o ciclo.
}