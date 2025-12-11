package dev.pedrovbb.controladorpagamentos.dto;

import lombok.Data;

import java.util.List;

@Data
public class ClienteResponseDTO {
	private String nomePagador;
	private String cpfPagador;
	private String enderecoPagador;
	private String telefonePagador;
	private String emailPagador;
	private String nomePaciente;
	private String cpfPaciente;
	private Boolean permitidoExportar;

	// Referencia a lista de Transacoes na forma SIMPLIFICADA
	private List<TransactionSimplificadaDTO> transacoes;
}
