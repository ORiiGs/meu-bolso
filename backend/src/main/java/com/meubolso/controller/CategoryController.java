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
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.meubolso.dto.CategoryRequestDTO;
import com.meubolso.dto.CategoryResponseDTO;
import com.meubolso.security.AuthenticatedUser;
import com.meubolso.service.CategoryService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;

    @GetMapping
    public List<CategoryResponseDTO> findAll(Authentication authentication) {
        return categoryService.findAll(AuthenticatedUser.from(authentication));
    }

    @GetMapping("/{id}")
    public CategoryResponseDTO findById(@PathVariable Long id, Authentication authentication) {
        return categoryService.findById(id, AuthenticatedUser.from(authentication));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryResponseDTO create(
            @RequestBody @Valid CategoryRequestDTO requestDTO,
            Authentication authentication
    ) {
        return categoryService.create(requestDTO, AuthenticatedUser.from(authentication));
    }

    @PutMapping("/{id}")
    public CategoryResponseDTO update(
            @PathVariable Long id,
            @RequestBody @Valid CategoryRequestDTO requestDTO,
            Authentication authentication
    ) {
        return categoryService.update(id, requestDTO, AuthenticatedUser.from(authentication));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id, Authentication authentication) {
        categoryService.delete(id, AuthenticatedUser.from(authentication));
    }
}
