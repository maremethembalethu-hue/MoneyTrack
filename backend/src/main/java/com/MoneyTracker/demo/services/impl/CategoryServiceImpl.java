package com.MoneyTracker.demo.services.impl;

import com.MoneyTracker.demo.services.CategoryService;
import com.MoneyTracker.demo.dao.CategoryDao;
import com.MoneyTracker.demo.exception.NotFoundException;
import com.MoneyTracker.demo.domain.entities.Category;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CategoryServiceImpl implements CategoryService {
    private final CategoryDao categoryDao;

    public CategoryService(CategoryDao categoryDao) {
        this.categoryDao = categoryDao;
    }

    public List<Category> getAll() {
        return categoryDao.findAll();
    }

    public Category getById(Long id) {
        return categoryDao.findById(id)
                .orElseThrow(() -> new NotFoundException("Category " + id + " not found"));
    }

    public Category create(Category category) {
        Long id = categoryDao.save(category);
        return getById(id);
    }

    public Category update(Long id, Category category) {
        category.setId(id);
        if (!categoryDao.update(category)) {
            throw new NotFoundException("Category " + id + " not found");
        }
        return getById(id);
    }

    public void delete(Long id) {
        if (!categoryDao.deleteById(id)) {
            throw new NotFoundException("Category " + id + " not found");
        }
    }
}