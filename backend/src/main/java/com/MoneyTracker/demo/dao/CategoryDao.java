package com.MoneyTracker.demo.dao;

import java.util.List;
import java.util.Optional;

import com.MoneyTracker.demo.domain.entities.Category;

public interface CategoryDao {

    List<Category> findAll();

    Optional<Category> findById(Long id);

    Long save(Category category); // returns generated id

    boolean update(Category category); // true if a row was changed

    boolean existsById(Long id);

    boolean deleteById(Long id); // true if a row was deleted

    /** Case-insensitive name check. excludeId (may be null) is ignored, so a rename to the same name is fine. */
    boolean existsByName(String name, Long excludeId);

    long countTransactions(Long categoryId); // how many transactions use this category
}