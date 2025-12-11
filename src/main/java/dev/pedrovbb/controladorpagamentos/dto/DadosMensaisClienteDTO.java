package dev.pedrovbb.controladorpagamentos.dto;

import java.math.BigDecimal;

public record DadosMensaisClienteDTO(
	String nomePagador,
	String cpfPagador,
	String enderecoPagador,
	String telefonePagador,
	String emailPagador,
	String nomePaciente,
	String cpfPaciente,
	int ano,
	int mes,
	BigDecimal somaValores
) {}