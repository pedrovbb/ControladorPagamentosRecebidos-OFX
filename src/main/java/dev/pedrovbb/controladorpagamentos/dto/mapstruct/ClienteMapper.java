package dev.pedrovbb.controladorpagamentos.dto.mapstruct;

import dev.pedrovbb.controladorpagamentos.domain.Cliente;
import dev.pedrovbb.controladorpagamentos.dto.ClienteResponseDTO;
import dev.pedrovbb.controladorpagamentos.dto.ClienteSimplificadoDTO;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", injectionStrategy = InjectionStrategy.SETTER, uses = {TransactionMapper.class})
public interface ClienteMapper {

	// Mapeamento Principal: Entidade Cliente -> DTO de Resposta
	// O MapStruct usa o TransactionMapper para converter 'transacoes' para List<TransactionSimplificadaDTO>
	@Mapping(target = "transacoes", source = "transacoes")
	ClienteResponseDTO toClienteResponseDTO(Cliente cliente);

	// Mapeamento Simplificado: Entidade Cliente -> DTO Simplificado
	// Este DTO é usado dentro do TransactionResponseDTO para evitar a recursão
	ClienteSimplificadoDTO toClienteSimplificadoDTO(Cliente cliente);

	List<ClienteResponseDTO> toClienteResponseDTOList(List<Cliente> clientes);
}