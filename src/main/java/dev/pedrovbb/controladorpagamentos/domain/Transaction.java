package dev.pedrovbb.controladorpagamentos.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Transação financeira importada de um arquivo OFX.
 */
@Entity
@Table(name = "ofx_transaction")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Transaction {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	/** Conta à qual a transação pertence. */
	@ManyToOne(fetch = FetchType.LAZY)
	private Account account;

	@ManyToOne(fetch = FetchType.LAZY)
	private Cliente cliente;

	/** ID da transação no arquivo OFX (usado para idempotência). */
	private String ofxTransactionId;

	/** Data contábil da transação. */
	private LocalDate date;

	/** Data da importação */
	private LocalDate importDate = LocalDate.now();

	/** Valor da transação. Débito negativo, crédito positivo. */
	private BigDecimal amount;

	/** Tipo (DEBIT/CREDIT). */
	@Enumerated(EnumType.STRING)
	private TypeTransaction type;

	/** Origem/Destino. */
	private String payee;

	/** Observações */
	private String memo;

	/** Arquivo de origem (opcional). */
	private Long importedFileId;
}
