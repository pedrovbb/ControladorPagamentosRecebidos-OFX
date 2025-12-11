package dev.pedrovbb.controladorpagamentos.dto;

import lombok.Data;

@Data
public class ClienteSimplificadoDTO {
	private String nomePagador;
	private String cpfPagador;
	private String nomePaciente;
	private String cpfPaciente;
}
