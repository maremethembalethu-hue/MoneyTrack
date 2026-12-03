package com.MoneyTracker.demo.services;

import java.util.List;
import java.util.Optional;

import com.MoneyTracker.demo.domain.entities.Category;

public interface CategoryService {

    List<Category> getAll();

    Optional<Category> getById(Long id);

    Category create(Category category);

    boolean isExists(Long id);

    Category update(Long id, Category category);

    void delete(Long id);

}