package dev.pedrovbb.controladorpagamentos.controller;

import dev.pedrovbb.controladorpagamentos.dto.ImportResponseDTO;
import dev.pedrovbb.controladorpagamentos.service.ImportService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/v1/import")
@RequiredArgsConstructor
public class ImportController {

	private final ImportService importService;

	/** Dispara a importação dos arquivos OFX no diretório configurado. */
	@PostMapping("/importExtratosOFX")
	@Operation(summary = "Importa arquivos OFX", description = "Dispara a importação de todos os arquivos OFX no diretório configurado.")
	public ResponseEntity<String> importOfxFromDir() {
		try {
			// FIXME Corrigir o retorno para usar o DTO de Response de Importacao
			importService.importOfxFromDir();

			String msg = "Importação dos extratos concluída com sucesso!";
			log.info(msg);
			return ResponseEntity.ok(msg);
		} catch (Exception e) {
			log.error("Erro ao importar extratos: {}", e.getMessage(), e);
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Erro: " + e.getMessage());
		}
	}

	/** Dispara a importação dos dados dos clientes */
	@PostMapping("/importClients")
	@Operation(summary = "Importa clientes", description = "Dispara a importação dos dados dos clientes no arquivos configurado.")
	public ResponseEntity<?> importClients() {
		try {
			ImportResponseDTO result = importService.importClients();

			// Nenhum erro → sucesso total
			if (result.errorCount() == 0) {
				return ResponseEntity.ok(result);
			}

			// Alguns erros → retorno "parcial"
			if (result.successCount() > 0) {
				return ResponseEntity.status(207).body(result);
			}

			// Todos erro → 400 Bad Request
			return ResponseEntity.badRequest().body(result);
		} catch (Exception e) {
			log.error("Erro ao importar clientes: {}", e.getMessage(), e);
			return ResponseEntity.internalServerError().body("Erro ao importar clientes: " + e.getMessage());
		}
	}

	@PostMapping("/clearBD")
	@Operation(summary = "Deleta o Banco de dados", description = "Deleta todos os dados do Banco de Dados.")
	public ResponseEntity<String> clearBD() {
		try {
			importService.clearBD();
			return ResponseEntity.ok("Banco de dados limpo com sucesso!");
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
				.body("Erro ao reimportar: " + e.getMessage());
		}
	}
}
