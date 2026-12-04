package com.meubolso.service;

import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.meubolso.dto.CategoryRequestDTO;
import com.meubolso.dto.CategoryResponseDTO;
import com.meubolso.entity.AppUser;
import com.meubolso.entity.Category;
import com.meubolso.exception.ResourceNotFoundException;
import com.meubolso.repository.CategoryRepository;
import com.meubolso.repository.TransactionRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final TransactionRepository transactionRepository;

    public List<CategoryResponseDTO> findAll(AppUser appUser) {
        return categoryRepository.findByUser(appUser)
                .stream()
                .sorted(Comparator.comparing(Category::getName, String.CASE_INSENSITIVE_ORDER))
                .map(this::toResponseDTO)
                .toList();
    }

    public CategoryResponseDTO findById(Long id, AppUser appUser) {
        return toResponseDTO(findOwned(id, appUser));
    }

    public CategoryResponseDTO create(CategoryRequestDTO requestDTO, AppUser appUser) {
        Category category = new Category();
        category.setUser(appUser);
        fillFields(category, requestDTO);

        return toResponseDTO(categoryRepository.save(category));
    }

    public CategoryResponseDTO update(Long id, CategoryRequestDTO requestDTO, AppUser appUser) {
        Category category = findOwned(id, appUser);
        fillFields(category, requestDTO);

        return toResponseDTO(categoryRepository.save(category));
    }

    @Transactional
    public void delete(Long id, AppUser appUser) {
        Category category = findOwned(id, appUser);

        // Apaga primeiro os lançamentos da categoria, depois a categoria.
        transactionRepository.deleteByCategory(category);
        categoryRepository.delete(category);
    }

    // Busca a categoria garantindo que ela pertence ao usuário logado.
    // Se for de outra pessoa, responde como se não existisse.
    public Category findOwned(Long id, AppUser appUser) {
        return categoryRepository.findByIdAndUser(id, appUser)
                .orElseThrow(() -> new ResourceNotFoundException("Categoria não encontrada"));
    }

    private void fillFields(Category category, CategoryRequestDTO requestDTO) {
        category.setName(requestDTO.getName().trim());
        category.setColor(requestDTO.getColor().toLowerCase());
        category.setMonthlyLimit(requestDTO.getMonthlyLimit());
    }

    private CategoryResponseDTO toResponseDTO(Category category) {
        return new CategoryResponseDTO(
                category.getId(),
                category.getName(),
                category.getColor(),
                category.getMonthlyLimit(),
                category.getCreatedAt()
        );
    }
}
