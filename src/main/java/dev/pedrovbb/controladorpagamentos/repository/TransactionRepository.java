package dev.pedrovbb.controladorpagamentos.repository;

import dev.pedrovbb.controladorpagamentos.domain.Transaction;
import dev.pedrovbb.controladorpagamentos.domain.TypeTransaction;
import dev.pedrovbb.controladorpagamentos.dto.DadosMensaisClienteDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

	Optional<Transaction> findByAccountIdAndOfxTransactionId(Long accountId, String ofxTransactionId);

	List<Transaction> findByAccountIdAndDateBetween(Long accountId, LocalDate start, LocalDate end);

	@Query("SELECT t FROM Transaction t WHERE FUNCTION('date_part', 'month', t.date) = :month AND FUNCTION('date_part', 'year', t.date) = :year")
	List<Transaction> findByMonthAndYear(@Param("month") int month, @Param("year") int year);

	List<Transaction> findByType(TypeTransaction type);

	@Query("""
		    SELECT new dev.pedrovbb.controladorpagamentos.dto.DadosMensaisClienteDTO(
		        c.nomePagador,
		        c.cpfPagador,
		        c.enderecoPagador,
		        c.telefonePagador,
		        c.emailPagador,
		        c.nomePaciente,
		        c.cpfPaciente,
		        CAST(FUNCTION('date_part', 'year', t.date) AS integer),
		        CAST(FUNCTION('date_part', 'month', t.date) AS integer),
		        SUM(t.amount)
		    )
		    FROM Transaction t
		    JOIN t.cliente c
			WHERE c.permitidoExportar = TRUE
		    GROUP BY
		        c.nomePagador, c.cpfPagador, c.enderecoPagador,
		        c.telefonePagador, c.emailPagador,
		        c.nomePaciente, c.cpfPaciente,
		        FUNCTION('date_part', 'year', t.date),
		        FUNCTION('date_part', 'month', t.date)
		    ORDER BY c.nomePagador, FUNCTION('date_part', 'year', t.date), FUNCTION('date_part', 'month', t.date)
		""")
	List<DadosMensaisClienteDTO> findSumAmountGroupedByClienteAndMonth();
}
