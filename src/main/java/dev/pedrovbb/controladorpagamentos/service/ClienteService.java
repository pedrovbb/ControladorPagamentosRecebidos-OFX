package dev.pedrovbb.controladorpagamentos.service;

import dev.pedrovbb.controladorpagamentos.domain.Cliente;
import dev.pedrovbb.controladorpagamentos.dto.ClienteResponseDTO;
import dev.pedrovbb.controladorpagamentos.dto.mapstruct.ClienteMapper;
import dev.pedrovbb.controladorpagamentos.repository.ClienteRepository;
import dev.pedrovbb.controladorpagamentos.utils.MyStringUtils;
import javassist.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class ClienteService {
	private final ClienteRepository clienteRepository;
	private final ClienteMapper clienteMapper;

	public Cliente findByCpfOrCreate(Cliente cliente) {
		return findByCpfPagador(cliente.getCpfPagador())
			.orElseGet(() -> save(cliente));
	}

	public Cliente save(Cliente cliente) {
		return clienteRepository.save(cliente);
	}

	public void saveOrUpdateExistente(Cliente excelClient) {
		// TODO A intencao aqui eh verificar se na importacao recebendo o CPF completo, existe um cliente com o mesmo CPF mascarado
		//		var clienteExistente = clienteRepository.findByCpfPagadorContaining(MyStringUtils.getApenasNumeros(excelClient.getCpfPagador()).substring(3,9));
	}

	public Optional<Cliente> findByCpfPagador(String cpf) {
		return clienteRepository.findByCpfPagadorContaining(MyStringUtils.getApenasNumeros(cpf));
	}

	public void deleteAll() {
		clienteRepository.deleteAll();
	}

	public List<ClienteResponseDTO> findAll() {
		return clienteMapper.toClienteResponseDTOList(clienteRepository.findAll());
	}

	@Transactional
	public void updateIsPermitidoExportar(String cpf, boolean isPermitidoExportar) throws NotFoundException {
		Cliente cliente = findByCpfPagador(cpf)
			.orElseThrow(() -> new NotFoundException("Cliente não encontrado. CPF: " + cpf));
		cliente.setPermitidoExportar(isPermitidoExportar);
		clienteRepository.save(cliente);
	}
}
