package com.meubolso.service;

import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.meubolso.dto.TransactionRequestDTO;
import com.meubolso.dto.TransactionResponseDTO;
import com.meubolso.entity.AppUser;
import com.meubolso.entity.Category;
import com.meubolso.entity.Transaction;
import com.meubolso.exception.ResourceNotFoundException;
import com.meubolso.repository.TransactionRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TransactionService {

    // Mais recentes primeiro; no mesmo dia, o último cadastrado primeiro.
    public static final Comparator<Transaction> NEWEST_FIRST =
            Comparator.comparing(Transaction::getDate).thenComparing(Transaction::getId).reversed();

    private final TransactionRepository transactionRepository;
    private final CategoryService categoryService;

    @Transactional(readOnly = true)
    public List<TransactionResponseDTO> findByMonth(String month, AppUser appUser) {
        YearMonth yearMonth = MonthParser.parse(month);

        return findEntitiesByMonth(yearMonth, appUser)
                .stream()
                .sorted(NEWEST_FIRST)
                .map(TransactionService::toResponseDTO)
                .toList();
    }

    public List<Transaction> findEntitiesByMonth(YearMonth yearMonth, AppUser appUser) {
        return transactionRepository.findByCategory_UserAndDateBetween(
                appUser,
                yearMonth.atDay(1),
                yearMonth.atEndOfMonth()
        );
    }

    @Transactional(readOnly = true)
    public TransactionResponseDTO findById(Long id, AppUser appUser) {
        return toResponseDTO(findOwned(id, appUser));
    }

    @Transactional
    public TransactionResponseDTO create(TransactionRequestDTO requestDTO, AppUser appUser) {
        Transaction transaction = new Transaction();
        fillFields(transaction, requestDTO, appUser);

        return toResponseDTO(transactionRepository.save(transaction));
    }

    @Transactional
    public TransactionResponseDTO update(Long id, TransactionRequestDTO requestDTO, AppUser appUser) {
        Transaction transaction = findOwned(id, appUser);
        fillFields(transaction, requestDTO, appUser);

        return toResponseDTO(transactionRepository.save(transaction));
    }

    @Transactional
    public void delete(Long id, AppUser appUser) {
        transactionRepository.delete(findOwned(id, appUser));
    }

    private Transaction findOwned(Long id, AppUser appUser) {
        return transactionRepository.findByIdAndCategory_User(id, appUser)
                .orElseThrow(() -> new ResourceNotFoundException("Lançamento não encontrado"));
    }

    private void fillFields(Transaction transaction, TransactionRequestDTO requestDTO, AppUser appUser) {
        // findOwned impede usar a categoria de outro usuário.
        Category category = categoryService.findOwned(requestDTO.getCategoryId(), appUser);

        transaction.setDescription(requestDTO.getDescription().trim());
        transaction.setAmount(requestDTO.getAmount());
        transaction.setType(requestDTO.getType());
        transaction.setDate(requestDTO.getDate());
        transaction.setCategory(category);
    }

    public static TransactionResponseDTO toResponseDTO(Transaction transaction) {
        Category category = transaction.getCategory();

        return new TransactionResponseDTO(
                transaction.getId(),
                transaction.getDescription(),
                transaction.getAmount(),
                transaction.getType(),
                transaction.getDate(),
                category.getId(),
                category.getName(),
                category.getColor()
        );
    }
}
