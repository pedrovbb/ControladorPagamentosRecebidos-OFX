package dev.pedrovbb.controladorpagamentos.controller;

import dev.pedrovbb.controladorpagamentos.dto.ClienteResponseDTO;
import dev.pedrovbb.controladorpagamentos.service.ClienteService;
import io.swagger.v3.oas.annotations.Operation;
import javassist.NotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/cliente")
@RequiredArgsConstructor
public class ClienteController {

	private final ClienteService clienteService;

	/** Endpoint para listar todas as contas. */
	@GetMapping("/listAllClientes")
	@Operation(summary = "Listar Clientes", description = "Retorna todos os clientes cadastradas no sistema.")
	public List<ClienteResponseDTO> listAllClientes() {
		return clienteService.findAll();
	}

	@PatchMapping("/{cpf}/permitido-exportar")
	@Operation(summary = "Atualizar Permissão de Exportação", description = "Atualiza o status de permissão de exportação do cliente.")
	public ResponseEntity<String> updatePermitidoExportar(@PathVariable String cpf, @RequestParam boolean isPermitidoExportar) {
		try {
			clienteService.updateIsPermitidoExportar(cpf, isPermitidoExportar);
			return ResponseEntity.ok("Cliente " + cpf + " atualizado");
		} catch (NotFoundException e) {
			log.error(e.getMessage(), e);
			return ResponseEntity.internalServerError().body("Erro ao atualizar cliente: " + e.getMessage());
		} catch (Exception e) {
			log.error("Erro ao atualizar permissão de exportação para o CPF {}: {}", cpf, e.getMessage(), e);
			return ResponseEntity.internalServerError().body("Erro ao atualizar cliente: " + e.getMessage());
		}
	}

}
