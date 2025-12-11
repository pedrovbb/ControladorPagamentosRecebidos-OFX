package dev.pedrovbb.controladorpagamentos.repository;

import dev.pedrovbb.controladorpagamentos.domain.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {
	// Spring Data JPA traduz isso para:
	// WHERE cpfPagador LIKE %valor%
	Optional<Cliente> findByCpfPagadorContaining(String cpfPagador);
}
