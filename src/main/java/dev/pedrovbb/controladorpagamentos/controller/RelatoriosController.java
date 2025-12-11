package dev.pedrovbb.controladorpagamentos.controller;

import dev.pedrovbb.controladorpagamentos.dto.DadosMensaisClienteDTO;
import dev.pedrovbb.controladorpagamentos.service.ExcelExportService;
import dev.pedrovbb.controladorpagamentos.service.TransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@RestController
@RequestMapping("/api/v1/relatorios")
@RequiredArgsConstructor
public class RelatoriosController {
	private final TransactionService transacaoService;
	private final ExcelExportService excelExporterService;

	@GetMapping("/exportar-mensal-excel")
	public ResponseEntity<Resource> exportarRelatorioMensalExcel() throws IOException {
		// Busca os dados já agregados do serviço
		List<DadosMensaisClienteDTO> dadosAgregados = transacaoService.buscarSomatorioMensalPorCliente();

		// Geração do arquivo Excel
		byte[] excelBytes = excelExporterService.generateMonthlyReport(dadosAgregados);

		// ... Configuração da resposta HTTP para download ...
		ByteArrayResource resource = new ByteArrayResource(excelBytes);

		// 1. Obter a data e hora atual
		LocalDateTime now = LocalDateTime.now();

		// 2. Definir o formato desejado (AAAAMMDDHHmm)
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmm");
		String timestamp = now.format(formatter); // Exemplo: 202512071532

		// 3. Criar o nome do arquivo dinâmico
		String filename = "relatorio_mensal_" + timestamp + ".xlsx";

		// 4. Configurar o cabeçalho
		HttpHeaders headers = new HttpHeaders();
		headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename);

		return ResponseEntity.ok()
			.headers(headers)
			.contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
			.contentLength(excelBytes.length)
			.body(resource);
	}
}
