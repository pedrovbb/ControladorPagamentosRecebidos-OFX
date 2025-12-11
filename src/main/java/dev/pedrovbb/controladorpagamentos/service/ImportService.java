package dev.pedrovbb.controladorpagamentos.service;

import dev.pedrovbb.controladorpagamentos.domain.Account;
import dev.pedrovbb.controladorpagamentos.domain.Cliente;
import dev.pedrovbb.controladorpagamentos.domain.Transaction;
import dev.pedrovbb.controladorpagamentos.dto.ImportResponseDTO;
import dev.pedrovbb.controladorpagamentos.dto.ItemErrorDTO;
import dev.pedrovbb.controladorpagamentos.dto.OfxParseResult;
import dev.pedrovbb.controladorpagamentos.parser.OfxParserAdapter;
import dev.pedrovbb.controladorpagamentos.utils.MyStringUtils;
import dev.pedrovbb.controladorpagamentos.utils.PrePersisteValidationUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.DateUtil;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.FileInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * Responsável unicamente por importar arquivos OFX do diretório configurado.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ImportService {

	private final AccountService accountService;
	private final TransactionService transactionService;
	private final OfxParserAdapter parser;
	private final ClienteService clienteService;

	/** Diretório de importação dos OFX */
	@Value("${app.import.dir-ofx}")
	private String ofxImportDir;

	/** Arquivo que contem os dados completos dos pacientes, vindos do forms */
	@Value("${app.import.file-clients}")
	private String clientsFilePath;

	/**
	 * Importa todos os arquivos .ofx do diretório configurado.
	 * - Para cada arquivo, faz o parse e normaliza a conta e as transações;
	 * - Garante idempotência via TransactionService.saveIfNotExists().
	 */
	@Transactional
	public void importOfxFromDir() throws Exception {
		Path dir = Paths.get(ofxImportDir);

		try (Stream<Path> paths = Files.list(dir)) {
			for (Path file : paths.filter(f -> f.toString().toLowerCase().endsWith(".ofx")).toList()) {
				OfxParseResult parseResult = parser.parseOfxFile(file);
				Account account = accountService.findOrCreateAccount(parseResult.getAccount());
				for (Transaction tx : parseResult.getTransactions()) {
					tx.setAccount(account);
					transactionService.saveIfNotExists(tx);
				}
			}
		}
	}

	@Transactional
	public void clearBD() throws Exception {
		transactionService.deleteAll();
		accountService.deleteAll();
		clienteService.deleteAll();
	}

	@Transactional
	public ImportResponseDTO importClients() {
		int successCount = 0;
		int ignoredCount = 0;
		List<ItemErrorDTO> errors = new ArrayList<>();
		String cpf = null;

		// 1. Abrir o arquivo Excel
		try (FileInputStream fis = new FileInputStream(clientsFilePath)) {
			Workbook workbook = new XSSFWorkbook(fis);
			Sheet sheet = workbook.getSheetAt(0);

			// 2. Iterar sobre as linhas
			for (Row row : sheet) {
				if (row.getRowNum() == 0) continue; // pula cabeçalho

				int rowNumber = row.getRowNum() + 1; // para exibir linha real do Excel
				try {
					cpf = getCpfFromLine(row, 1);

					if (cpf == null || cpf.isBlank()) {
						errors.add(new ItemErrorDTO(rowNumber, "CPF vazio"));
						continue;
					}

					// Para evitar perder tempo buscando em base, consumindo api de cep e etc
					if (isCpfExistente(cpf)) {
						ignoredCount++;
						continue;
					}

					// 3. Cria os Clientes
					Cliente excelClient = createClientFromExcelLine(row);
					// 4. Persiste em base
					//					clienteService.saveOrUpdateExistente(excelClient);//FIXME Olha comentario no metodo
					clienteService.save(excelClient);
					successCount++;

				} catch (Exception e) {
					log.warn("Erro ao processar linha {}: {}", rowNumber, e.getMessage());
					errors.add(new ItemErrorDTO(rowNumber, e.getMessage()));
				}
			}

			workbook.close();
			log.info("Importação concluída. Sucesso: {}, Ignorados: {}, Erros: {}",
				successCount, ignoredCount, errors.size());

			return new ImportResponseDTO(successCount, ignoredCount, errors.size(), errors);
		} catch (Exception e) {
			log.error("Falha geral na importação de clientes. Último CPF processado: {}. Erro: {}",
				cpf, e.getMessage(), e);
			throw new RuntimeException("Erro ao importar clientes: " + e.getMessage(), e);
		}
	}

	private boolean isCpfExistente(String cpf) {
		return findClientByCpf(cpf).isPresent();
	}

	private Optional<Cliente> findClientByCpf(String cpf) {
		return clienteService.findByCpfPagador(cpf);
	}

	private String getCpfFromLine(Row row, int index) {
		return getCellValue(row.getCell(index));
	}

	private Cliente createClientFromExcelLine(Row row) throws InterruptedException {
		String nomePagador = MyStringUtils.formatarNomeProprio(getCellValue(row.getCell(0)));
		String cpfPagador = PrePersisteValidationUtils.validaERetornaApenasNumerosCpfCnpj(getCellValue(row.getCell(1)), true);
		String endereco = PrePersisteValidationUtils.buscarEnderecoSeCEP(getCellValue(row.getCell(2)));
		String telefone = PrePersisteValidationUtils.formatarEValidarCelular(getCellValue(row.getCell(3)));
		String email = PrePersisteValidationUtils.formatarEValidarEmail(getCellValue(row.getCell(4)));
		String nomePaciente = MyStringUtils.formatarNomeProprio(getCellValue(row.getCell(5)));
		String cpfPaciente = PrePersisteValidationUtils.validaERetornaApenasNumerosCpfCnpj(getCellValue(row.getCell(6)), false);

		return Cliente.builder()
			.nomePagador(nomePagador)
			.cpfPagador(cpfPagador)
			.enderecoPagador(endereco)
			.telefonePagador(telefone)
			.emailPagador(email)
			.nomePaciente(nomePaciente)
			.cpfPaciente(cpfPaciente)
			.build();
	}

	/**
	 * Método auxiliar para extrair o valor da célula como String, tratando diferentes tipos de células.
	 */
	private String getCellValue(Cell cell) {
		if (cell == null) {
			return null;
		}

		switch (cell.getCellType()) {
			case STRING:
				return cell.getStringCellValue();
			case NUMERIC:
				if (DateUtil.isCellDateFormatted(cell)) {
					// Trata datas (se houver alguma coluna de data)
					return String.valueOf(cell.getDateCellValue());
				} else {
					// Para números (CPF, Telefone, etc.), formatamos como String.
					// Isso evita que CPFs longos sejam lidos em notação científica.
					DataFormatter formatter = new DataFormatter();
					return formatter.formatCellValue(cell);
				}
			case BOOLEAN:
				return String.valueOf(cell.getBooleanCellValue());
			case FORMULA:
				return cell.getCellFormula();
			default:
				return null;
		}
	}

}
