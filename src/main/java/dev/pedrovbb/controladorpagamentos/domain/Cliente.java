package dev.pedrovbb.controladorpagamentos.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Entity
@Table(name = "cliente")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Cliente {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotBlank(message = "O nome do pagador é obrigatório")
	@Column(name = "NOME_PAGADOR", nullable = false)
	private String nomePagador;

	@NotBlank(message = "O CPF do pagador é obrigatório")
	@Column(name = "CPF_PAGADOR", unique = true, nullable = false)
	private String cpfPagador;

	//	@NotBlank(message = "O endereço é obrigatório")
	//	@Column(name = "ENDERECO_PAGADOR", nullable = false)
	@Column(name = "ENDERECO_PAGADOR")
	private String enderecoPagador;

	//	@NotBlank(message = "O telefone é obrigatório")
	//	@Column(name = "TELEFONE_PAGADOR", nullable = false)
	@Column(name = "TELEFONE_PAGADOR")
	private String telefonePagador;

	//	@NotBlank(message = "O e-mail é obrigatório")
	@Email(message = "Formato de e-mail inválido")
	//	@Column(name = "EMAIL_PAGADOR", nullable = false)
	@Column(name = "EMAIL_PAGADOR")
	private String emailPagador;

	@Column(name = "NOME_PACIENTE")
	private String nomePaciente;

	@Column(name = "CPF_PACIENTE")
	private String cpfPaciente;

	/**
	 * Define se este cliente deve ser incluído em relatórios de exportação
	 * O valor padrão é true.
	 */
	@Column(name = "PERMITIDO_EXPORTAR", nullable = false)
	@Builder.Default // Garante que o Lombok use este valor default no padrão Builder
	private Boolean permitidoExportar = true;

	// FIXME Corrigir mapper para tentar usar lazy em vez de eager
	@OneToMany(mappedBy = "cliente", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
	private List<Transaction> transacoes;
}
