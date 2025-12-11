package dev.pedrovbb.controladorpagamentos.utils;

import dev.pedrovbb.controladorpagamentos.dto.EnderecoApi;
import dev.pedrovbb.controladorpagamentos.exception.ClienteImportException;
import lombok.experimental.UtilityClass;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@UtilityClass
public class PrePersisteValidationUtils {

	public static String validaERetornaApenasNumerosCpfCnpj(String doc, boolean isObrigatorio) throws ClienteImportException {
		if (isDocMascarado(doc)) {
			return padronizaCpfMascarado(doc);
		}

		String numeros = MyStringUtils.getApenasNumeros(doc);

		if (!StringUtils.hasText(numeros) && !isObrigatorio) {
			return null;
		}

		if (numeros.length() == 11) {
			// CPF
			if (!isCPFValido(numeros)) {
				throw new ClienteImportException("CPF inválido: " + numeros);
			}
		} else if (numeros.length() == 14) {
			// CNPJ
			if (!isCNPJValido(numeros)) {
				throw new ClienteImportException("CNPJ inválido: " + numeros);
			}
		} else {
			throw new ClienteImportException("Documento inválido: quantidade de dígitos incorreta: " + numeros);
		}

		return numeros;
	}

	private static String padronizaCpfMascarado(String cpf) {
		if (!StringUtils.hasText(cpf)) return null;

		// 1. Remove toda a pontuacao (pontos e hifens)
		String cpfSemPontuacao = cpf.replaceAll("[.\\-]", "");

		// 2. Substitui os caracteres de mascara ('•' ou qualquer outro caractere nao-digito) por 'x'
		return cpfSemPontuacao.replaceAll("[^0-9]", "x");
	}

	private static boolean isDocMascarado(String doc) {
		if (!StringUtils.hasText(doc)) return false;
//		return !doc.equals(MyStringUtils.getApenasNumeros(doc));
		// TODO Melhorar essa verificacao
		return Objects.requireNonNull(MyStringUtils.getApenasNumeros(doc)).length() == 6;
	}

	// ---------------- CPF ----------------
	private static boolean isCPFValido(String cpf) {
		if (cpf.matches("(\\d)\\1{10}")) return false; // todos iguais

		try {
			int soma = 0, resto;
			for (int i = 1; i <= 9; i++) {
				soma += Integer.parseInt(cpf.substring(i - 1, i)) * (11 - i);
			}
			resto = (soma * 10) % 11;
			if (resto == 10) resto = 0;
			if (resto != Integer.parseInt(cpf.substring(9, 10))) return false;

			soma = 0;
			for (int i = 1; i <= 10; i++) {
				soma += Integer.parseInt(cpf.substring(i - 1, i)) * (12 - i);
			}
			resto = (soma * 10) % 11;
			if (resto == 10) resto = 0;

			return resto == Integer.parseInt(cpf.substring(10, 11));
		} catch (NumberFormatException e) {
			return false;
		}
	}

	// ---------------- CNPJ ----------------
	private static boolean isCNPJValido(String cnpj) {
		if (cnpj.matches("(\\d)\\1{13}")) return false; // todos iguais

		try {
			int soma = 0, resto;
			int[] peso1 = {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
			int[] peso2 = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};

			// Primeiro dígito verificador
			for (int i = 0; i < 12; i++) {
				soma += Integer.parseInt(cnpj.substring(i, i + 1)) * peso1[i];
			}
			resto = soma % 11;
			int digito1 = (resto < 2 ? 0 : 11 - resto);
			if (digito1 != Integer.parseInt(cnpj.substring(12, 13))) return false;

			// Segundo dígito verificador
			soma = 0;
			for (int i = 0; i < 13; i++) {
				soma += Integer.parseInt(cnpj.substring(i, i + 1)) * peso2[i];
			}
			resto = soma % 11;
			int digito2 = (resto < 2 ? 0 : 11 - resto);
			return digito2 == Integer.parseInt(cnpj.substring(13, 14));
		} catch (NumberFormatException e) {
			return false;
		}
	}

	// ---------------- TELEFONE ----------------

	// Regex para 11 dígitos no formato brasileiro: DDD (2) + Celular (9)
	private static final String REGEX_CELULAR_PADRONIZADO = "^([1-9]{2})(9[1-9])([0-9]{7})$";
	private static final Pattern PATTERN_CELULAR = Pattern.compile(REGEX_CELULAR_PADRONIZADO);
	private static final String DDD_PADRAO = "83"; // Paraíba

	/**
	 * Limpa, formata e valida o número de telefone brasileiro,
	 * adicionando o DDD padrão (83) e o 9, se necessário.
	 * * @param telefone String com ou sem formatação.
	 *
	 * @return O número padronizado (11 dígitos), ou null se for inválido.
	 */
	public static String formatarEValidarCelular(String telefone) throws ClienteImportException {
		if (!StringUtils.hasText(telefone)) {
			return null;
		}

		// 1. LIMPAR: Remove tudo que não for dígito.
		String telefoneLimpo = MyStringUtils.getApenasNumeros(telefone);

		int tamanho = telefoneLimpo.length();

		// 2. ACRESCENTAR DDD PADRÃO (83)
		// Se o número tiver 8 ou 9 dígitos, falta o DDD.
		if (tamanho == 8 || tamanho == 9) {
			telefoneLimpo = DDD_PADRAO + telefoneLimpo;
			tamanho = telefoneLimpo.length(); // Atualiza o tamanho para 10 ou 11
		}

		// 3. ACRESCENTAR O '9' (Celular)
		// Se o número tiver 10 dígitos (DDD + 8 dígitos) E o primeiro dígito
		// do número for maior que 5 (indicando que é um número móvel antigo).
		if (tamanho == 10) {
			// Verifica o primeiro dígito após o DDD
			// O terceiro caractere (índice 2) é o primeiro dígito do número.
			char primeiroDigito = telefoneLimpo.charAt(2);

			// Números de celular costumavam começar com 7, 8 ou 9.
			// Aqui, assumimos que se for 10 dígitos, e começar com 7, 8, ou 9, ele precisa do 9º dígito.
			if (primeiroDigito >= '6' && primeiroDigito <= '9') {
				// Insere o '9' após o DDD.
				String ddd = telefoneLimpo.substring(0, 2);
				String numeroSemDdd = telefoneLimpo.substring(2);

				telefoneLimpo = ddd + "9" + numeroSemDdd;
				tamanho = telefoneLimpo.length(); // Atualiza para 11
			}
		}

		// 4. VALIDAÇÃO FINAL: Verifica se o resultado é um celular válido de 11 dígitos
		Matcher matcher = PATTERN_CELULAR.matcher(telefoneLimpo);

		// A Regex verifica: [1-9]{2} (DDD) + 9[1-9] (9º dígito obrigatório + prefixo) + [0-9]{7}
		if (tamanho != 11 || !matcher.matches()) {
			throw new ClienteImportException("Numero de celular invalido");
		}

		return telefoneLimpo; // Retorna o número padronizado e válido
	}

	// ---------------- E-MAIL ----------------

	// Regex que define o padrão de e-mail.
	private static final String REGEX_EMAIL = "^[a-zA-Z0-9_+&*-]+(?:\\.[a-zA-Z0-9_+&*-]+)*@(?:[a-zA-Z0-9-]+\\.)+[a-zA-Z]{2,7}$";
	private static final Pattern PATTERN_EMAIL = Pattern.compile(REGEX_EMAIL);

	/**
	 * Valida se uma string é um endereço de e-mail válido.
	 * * @param email O endereço de e-mail a ser validado.
	 *
	 * @return true se o e-mail for válido, false caso contrário.
	 */
	public static String formatarEValidarEmail(String email) {
		if (!StringUtils.hasText(email)) {
			return null;
		}

		Matcher matcher = PATTERN_EMAIL.matcher(email);

		if (matcher.matches()) {
			return email;
		}
		throw new ClienteImportException("E-mail inválido.");
	}

	// ---------------- ENDEREÇO ----------------

	// Regex para validar o formato do CEP: 8 dígitos opcionais com ou sem hífen (xxxxx-xxx)
	private static final String REGEX_CEP = "^\\d{5}-?\\d{3}$";
	private static final Pattern PATTERN_CEP = Pattern.compile(REGEX_CEP);
	private static final String CEP_API_URL = "https://viacep.com.br/ws/%s/json/";
	private final RestTemplate restTemplate = new RestTemplate();

	/**
	 * Valida o formato e busca o endereço pelo CEP fornecido.
	 * * @param entrada String de entrada que pode ser um endereço ou um CEP.
	 *
	 * @return Um objeto Endereco com os dados, ou null se a busca falhar ou não for um CEP.
	 */
	public static String buscarEnderecoSeCEP(String entrada) throws InterruptedException {
		if (!StringUtils.hasText(entrada)) {
			return null;
		} else if (entrada.trim().length() > 10) { // Considero que foi digitado o endereço, não o CEP.
			return entrada;
		}

		// 1. LIMPEZA E VALIDAÇÃO DO FORMATO
		String cepFormatado = MyStringUtils.getApenasNumeros(entrada); // Remove hífens e outros não-dígitos
		Matcher matcher = PATTERN_CEP.matcher(Objects.requireNonNull(cepFormatado));

		// Se a entrada NÃO for um CEP, retorna nulo/lida de outra forma
		if (!matcher.matches()) {
			throw new ClienteImportException("CEP inválido.");
		}

		// 2. BUSCA DO ENDEREÇO PELA API (ViaCEP)
		System.out.println("CEP válido identificado: " + cepFormatado + ". Buscando endereço...");

		// Constroi a URL da API
		String urlCompleta = String.format(CEP_API_URL, cepFormatado);

		EnderecoApi endereco = restTemplate.getForObject(urlCompleta, EnderecoApi.class);
		Thread.sleep(500); // Evitar bloqueio da Api
		if (endereco != null && endereco.isErro()) {
			throw new IllegalArgumentException("Erro na API: CEP não encontrado na base de dados.");
		}
		return endereco != null ? endereco.toString() : null;
	}
}