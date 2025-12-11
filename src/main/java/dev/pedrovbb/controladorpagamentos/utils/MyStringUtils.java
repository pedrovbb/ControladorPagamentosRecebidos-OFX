package dev.pedrovbb.controladorpagamentos.utils;

import lombok.experimental.UtilityClass;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

@UtilityClass
public class MyStringUtils {

	/**
	 * Lista de palavras curtas que devem ser em minúsculas (a menos que estejam no início da frase).
	 */
	private static final List<String> PALAVRAS_MINUSCULAS = Arrays.asList(
		"de", "da", "do", "dos", "das", "e", "ou", "a", "o", "um", "uma", "para", "com", "por", "sem"
	);

	/**
	 * Formata uma string para o padrão de Nome Próprio (Title Case).
	 *
	 * @param nome O nome a ser formatado.
	 * @return O nome formatado em Nome Próprio.
	 */
	public static String formatarNomeProprio(String nome) {
		if (nome == null || nome.trim().isEmpty()) {
			return null;
		}

		// Normaliza a string, removendo espaços excessivos e convertendo para minúsculas
		String nomeNormalizado = nome.trim().toLowerCase(Locale.ROOT);

		// Divide a string em palavras
		String[] palavras = nomeNormalizado.split("\\s+");

		StringBuilder resultado = new StringBuilder();

		// Itera sobre cada palavra para formatar
		for (int i = 0; i < palavras.length; i++) {
			String palavra = palavras[i];

			if (palavra.isEmpty()) {
				continue;
			}

			// Verifica se a palavra é uma preposição/artigo curto
			boolean ehPalavraCurta = PALAVRAS_MINUSCULAS.contains(palavra);

			if (ehPalavraCurta) {
				// Palavras curtas ficam em minúsculas
				resultado.append(palavra);
			} else {
				// Capitaliza a primeira letra da palavra
				char primeiraLetra = Character.toUpperCase(palavra.charAt(0));
				resultado.append(primeiraLetra);

				// Adiciona o restante da palavra
				if (palavra.length() > 1) {
					resultado.append(palavra.substring(1));
				}
			}

			// Adiciona um espaço entre as palavras, exceto após a última
			if (i < palavras.length - 1) {
				resultado.append(" ");
			}
		}

		return resultado.toString();
	}

	public static String getApenasNumeros(String doc) {
		if (StringUtils.hasText(doc)) {
			return doc.replaceAll("\\D", "");
		}
		return null;
	}

	private static String formatarCPF(String cpf) {
		return cpf.substring(0, 3) + "." +
			cpf.substring(3, 6) + "." +
			cpf.substring(6, 9) + "-" +
			cpf.substring(9, 11);
	}

	private static String formatarCNPJ(String cnpj) {
		return cnpj.substring(0, 2) + "." +
			cnpj.substring(2, 5) + "." +
			cnpj.substring(5, 8) + "/" +
			cnpj.substring(8, 12) + "-" +
			cnpj.substring(12, 14);
	}

	public static String formataCpfCnpjExport(String document) {
		if (StringUtils.hasText(document)) {
			// Remove quaisquer caracteres não numéricos, garantindo apenas dígitos
			if (Objects.requireNonNull(document).length() == 11) {
				// Formato CPF: 000.000.000-00
				return formatarCPF(document);
			} else if (document.length() == 14) {
				// Formato CNPJ: 00.000.000/0000-00
				return formatarCNPJ(document);
			} else {
				// Não é um CPF nem CNPJ válido em termos de tamanho
				return document;
			}
		}
		return null;
	}

	/**
	 * Formata uma string de 11 dígitos como telefone brasileiro no padrão (XX) X XXXX-XXXX.
	 *
	 * @param telefone String contendo apenas os dígitos do telefone (Ex: "83999999999").
	 * @return String formatada (Ex: "(83) 9 9999-9999") ou a string original se for inválida.
	 */
	public String formatarTelefoneBrasil(String telefone) {
		if (StringUtils.hasText(telefone)) {
			// 1. Remove quaisquer caracteres não numéricos, garantindo apenas dígitos.
			String apenasDigitos = getApenasNumeros(telefone);

			// 2. Verifica se a string tem exatamente 11 dígitos (DDD + 9º dígito + 8 dígitos).
			assert apenasDigitos != null;
			if (apenasDigitos.length() != 11) {
				// Retorna o valor original (não formatado)
				return telefone;
			}

			/*
			 * 3. Aplica a máscara usando uma expressão regular.
			 * A expressão (\d{2}) captura os 2 primeiros dígitos (DDD).
			 * A expressão (\d{1}) captura o 9º dígito.
			 * A expressão (\d{4}) captura os 4 dígitos seguintes.
			 * A expressão (\d{4}) captura os 4 dígitos finais.
			 */
			return apenasDigitos.replaceAll("(\\d{2})(\\d{1})(\\d{4})(\\d{4})", "($1) $2 $3-$4");
		}
		return null;
	}
}