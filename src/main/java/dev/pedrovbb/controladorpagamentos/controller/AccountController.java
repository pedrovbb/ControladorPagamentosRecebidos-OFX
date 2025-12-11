package dev.pedrovbb.controladorpagamentos.controller;

import dev.pedrovbb.controladorpagamentos.domain.Account;
import dev.pedrovbb.controladorpagamentos.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;

    /** Endpoint para listar todas as contas. */
    @GetMapping
    @Operation(summary = "Listar contas", description = "Retorna todas as contas cadastradas no sistema.")
    public List<Account> listAllAccounts() {
        return accountService.listAccounts();
    }
}
