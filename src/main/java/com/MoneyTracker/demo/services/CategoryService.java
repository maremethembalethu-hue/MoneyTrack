package com.MoneyTracker.demo.services;

import com.MoneyTracker.demo.domain.entities.Category;

public interface CategoryService {

    public List<Category> getAll();

    public Category getById(Long id);

    public Category create(Category category);

    public Category update(Long id, Category category);

    public void delete(Long id);

}