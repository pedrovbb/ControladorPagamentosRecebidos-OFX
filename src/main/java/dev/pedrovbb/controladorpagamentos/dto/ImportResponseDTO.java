package dev.pedrovbb.controladorpagamentos.dto;

import java.util.List;

public record ImportResponseDTO(
	int successCount,
	int ignoredCount,
	int errorCount,
	List<ItemErrorDTO> errors
) {}

