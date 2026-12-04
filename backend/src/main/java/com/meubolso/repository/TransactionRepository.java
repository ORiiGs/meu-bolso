package com.meubolso.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.meubolso.entity.AppUser;
import com.meubolso.entity.Category;
import com.meubolso.entity.Transaction;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByCategory_UserAndDateBetween(AppUser user, LocalDate start, LocalDate end);

    Optional<Transaction> findByIdAndCategory_User(Long id, AppUser user);

    void deleteByCategory(Category category);
}
