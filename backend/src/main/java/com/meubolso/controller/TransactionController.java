package com.meubolso.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.meubolso.dto.TransactionRequestDTO;
import com.meubolso.dto.TransactionResponseDTO;
import com.meubolso.security.AuthenticatedUser;
import com.meubolso.service.TransactionService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/transactions")
@RequiredArgsConstructor
public class TransactionController {

    private final TransactionService transactionService;

    // Exemplo: GET /transactions?month=2026-12
    @GetMapping
    public List<TransactionResponseDTO> findByMonth(
            @RequestParam(required = false) String month,
            Authentication authentication
    ) {
        return transactionService.findByMonth(month, AuthenticatedUser.from(authentication));
    }

    @GetMapping("/{id}")
    public TransactionResponseDTO findById(@PathVariable Long id, Authentication authentication) {
        return transactionService.findById(id, AuthenticatedUser.from(authentication));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransactionResponseDTO create(
            @RequestBody @Valid TransactionRequestDTO requestDTO,
            Authentication authentication
    ) {
        return transactionService.create(requestDTO, AuthenticatedUser.from(authentication));
    }

    @PutMapping("/{id}")
    public TransactionResponseDTO update(
            @PathVariable Long id,
            @RequestBody @Valid TransactionRequestDTO requestDTO,
            Authentication authentication
    ) {
        return transactionService.update(id, requestDTO, AuthenticatedUser.from(authentication));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, Authentication authentication) {
        transactionService.delete(id, AuthenticatedUser.from(authentication));
    }
}
