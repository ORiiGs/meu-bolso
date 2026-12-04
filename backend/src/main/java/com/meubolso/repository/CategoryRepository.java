package com.meubolso.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.meubolso.entity.AppUser;
import com.meubolso.entity.Category;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    List<Category> findByUser(AppUser user);

    Optional<Category> findByIdAndUser(Long id, AppUser user);
}
