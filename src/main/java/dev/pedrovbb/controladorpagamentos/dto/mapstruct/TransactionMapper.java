package dev.pedrovbb.controladorpagamentos.dto.mapstruct;

import dev.pedrovbb.controladorpagamentos.domain.Transaction;
import dev.pedrovbb.controladorpagamentos.dto.TransactionResponseDTO;
import dev.pedrovbb.controladorpagamentos.dto.TransactionSimplificadaDTO;
import org.mapstruct.InjectionStrategy;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring", injectionStrategy = InjectionStrategy.SETTER, uses = {ClienteMapper.class})
public interface TransactionMapper {

	// Mapeamento Principal: Entidade Transaction -> DTO de Resposta
	// O MapStruct usa o ClienteMapper para converter 'cliente' para ClienteSimplificadoDTO
	@Mapping(target = "cliente", source = "cliente")
	TransactionResponseDTO toTransactionResponseDTO(Transaction transaction);

	// Mapeamento Simplificado: Entidade Transaction -> DTO Simplificado
	// Este DTO é usado dentro do ClienteResponseDTO para evitar a recursão
	TransactionSimplificadaDTO toTransactionSimplificadaDTO(Transaction transaction);

	List<TransactionResponseDTO> toTransactionResponseDTOList(List<Transaction> transactions);
}