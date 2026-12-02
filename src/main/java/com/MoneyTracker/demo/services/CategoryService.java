package com.MoneyTracker.demo.services;

import com.MoneyTracker.demo.domain.entities.Category;

public interface CategoryService {

    List<Category> getAll();

    Category getById(Long id);

    Category create(Category category);

    Category update(Long id, Category category);

    void delete(Long id);

}