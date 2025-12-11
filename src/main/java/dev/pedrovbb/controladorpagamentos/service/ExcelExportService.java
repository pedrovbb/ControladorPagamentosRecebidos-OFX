package dev.pedrovbb.controladorpagamentos.service;

import dev.pedrovbb.controladorpagamentos.dto.DadosMensaisClienteDTO;
import dev.pedrovbb.controladorpagamentos.utils.MyStringUtils;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DataFormat;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Service
public class ExcelExportService {
	public byte[] generateMonthlyReport(List<DadosMensaisClienteDTO> dadosMensais) throws IOException {
		// Agrupar os dados por MÊS/ANO para criar as abas, garantindo a ordenação cronológica
		// O TreeMap ordena as chaves (strings como "2024-01", "2024-02") automaticamente.
		Map<String, List<DadosMensaisClienteDTO>> dadosAgrupadosPorMes = dadosMensais.stream()
			.collect(Collectors.groupingBy(
				dto -> dto.ano() + "-" + String.format("%02d", dto.mes()), // Chave de ordenação: Ex: "2024-01"
				TreeMap::new, // Garante que a estrutura de saída seja um TreeMap ordenado
				Collectors.toList()
			));

		try (Workbook workbook = new XSSFWorkbook();
			 ByteArrayOutputStream out = new ByteArrayOutputStream()) {

			// O loop itera sobre as chaves em ordem cronológica
			for (Map.Entry<String, List<DadosMensaisClienteDTO>> entry : dadosAgrupadosPorMes.entrySet()) {

				List<DadosMensaisClienteDTO> dadosDoMes = entry.getValue();

				// Formato do nome da aba: MÊS/ANO
				String nomeAba = getMonthNamePtBr(dadosDoMes.getFirst().mes()) + "_" + dadosDoMes.getFirst().ano();
				Sheet sheet = workbook.createSheet(nomeAba);

				// --- CABEÇALHO ---
				String[] colunas = {
					"Nome Pagador", "CPF Pagador", "Endereço Pagador",
					"Telefone Pagador", "Email Pagador", "Nome Paciente",
					"CPF Paciente", "Soma das Transferências no Mês"
				};
				Row headerRow = sheet.createRow(0);

				CellStyle headerStyle = workbook.createCellStyle();

				// 1. Configuração da Cor de Fundo (Azul Claro/Ciano)
				headerStyle.setFillForegroundColor(IndexedColors.PALE_BLUE.getIndex()); // Cor de fundo azul claro/ciano
				headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);

				// 2. Configuração das Bordas (Estilo "Médio" geralmente implica em bordas visíveis)
				headerStyle.setBorderBottom(BorderStyle.THIN);
				headerStyle.setBorderTop(BorderStyle.THIN);
				headerStyle.setBorderRight(BorderStyle.THIN);
				headerStyle.setBorderLeft(BorderStyle.THIN);
				headerStyle.setBottomBorderColor(IndexedColors.DARK_BLUE.getIndex()); // cor da borda escura
				headerStyle.setAlignment(HorizontalAlignment.CENTER);

				// 3. Configuração da Fonte (Continua Negrito e muda a cor da fonte para Escuro/Branco)
				Font font = workbook.createFont();
				font.setBold(true);
				headerStyle.setFont(font);

				for (int i = 0; i < colunas.length; i++) {
					Cell cell = headerRow.createCell(i);
					cell.setCellValue(colunas[i].toUpperCase());
					cell.setCellStyle(headerStyle);
				}

				// --- PREENCHIMENTO DOS DADOS ---
				int rowNum = 1;
				// Estilo para o valor (moeda)
				CellStyle currencyStyle = workbook.createCellStyle();
				DataFormat format = workbook.createDataFormat();
				currencyStyle.setDataFormat(format.getFormat("R$ #,##0.00"));

				for (DadosMensaisClienteDTO dado : dadosDoMes) {
					Row row = sheet.createRow(rowNum++);

					int col = 0;
					row.createCell(col++).setCellValue(dado.nomePagador());
					row.createCell(col++).setCellValue(MyStringUtils.formataCpfCnpjExport(dado.cpfPagador()));
					row.createCell(col++).setCellValue(dado.enderecoPagador());
					row.createCell(col++).setCellValue(MyStringUtils.formatarTelefoneBrasil(dado.telefonePagador()));
					row.createCell(col++).setCellValue(dado.emailPagador());
					row.createCell(col++).setCellValue(dado.nomePaciente());
					row.createCell(col++).setCellValue(MyStringUtils.formataCpfCnpjExport(dado.cpfPaciente()));

					// Célula da Soma das Transações
					Cell valorCell = row.createCell(col++);
					valorCell.setCellValue(dado.somaValores().doubleValue());
					valorCell.setCellStyle(currencyStyle);
				}

				// Ajustar o tamanho das colunas baseado no conteudo + extra padding
				final int EXTRA_PADDING = 800;
				for (int i = 0; i < colunas.length; i++) {
					sheet.autoSizeColumn(i);
					sheet.setColumnWidth(i, sheet.getColumnWidth(i) + EXTRA_PADDING);
				}
			}

			workbook.write(out);
			return out.toByteArray();
		}
	}

	private String getMonthNamePtBr(int month) {
		return switch (month) {
			case 1 -> "JANEIRO";
			case 2 -> "FEVEREIRO";
			case 3 -> "MARÇO";
			case 4 -> "ABRIL";
			case 5 -> "MAIO";
			case 6 -> "JUNHO";
			case 7 -> "JULHO";
			case 8 -> "AGOSTO";
			case 9 -> "SETEMBRO";
			case 10 -> "OUTUBRO";
			case 11 -> "NOVEMBRO";
			case 12 -> "DEZEMBRO";
			default -> "INVÁLIDO";
		};
	}
}