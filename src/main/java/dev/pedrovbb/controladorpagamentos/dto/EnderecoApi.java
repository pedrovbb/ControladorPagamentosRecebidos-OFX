package dev.pedrovbb.controladorpagamentos.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class EnderecoApi {
	private String cep;
	private String logradouro;
	private String complemento;
	private String bairro;
	private String localidade; // Cidade
	private String uf;         // Estado
	// A ViaCEP retorna o campo "erro" em caso de CEP não encontrado.
	@JsonProperty("erro")
	private boolean isErro;

	@Override
	public String toString() {
		return logradouro + ", " + bairro + ", " + localidade + " - " + uf + ", " + cep;
	}
}