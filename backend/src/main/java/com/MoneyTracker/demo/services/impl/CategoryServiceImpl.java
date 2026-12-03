package com.MoneyTracker.demo.services.impl;

import com.MoneyTracker.demo.services.CategoryService;
import com.MoneyTracker.demo.dao.CategoryDao;
import com.MoneyTracker.demo.exception.NotFoundException;
import com.MoneyTracker.demo.domain.entities.Category;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class CategoryServiceImpl implements CategoryService {
    private final CategoryDao categoryDao;

    public CategoryServiceImpl(CategoryDao categoryDao) {
        this.categoryDao = categoryDao;
    }

    @Override
    public List<Category> getAll() {
        return categoryDao.findAll();
    }

    @Override
    public Optional<Category> getById(Long id) {
        return categoryDao.findById(id);
    }

    @Override
    public Category create(Category category) {
        Long id = categoryDao.save(category);
        return getById(id)
                .orElseThrow(() -> new NotFoundException("Category " + id + " not found"));
    }

    @Override
    public Category update(Long id, Category category) {
        category.setId(id);
        if (!categoryDao.update(category)) {
            throw new NotFoundException("Category " + id + " not found");
        }
        return getById(id).orElseThrow(() -> new NotFoundException("Category " + id + " not found"));
    }

    @Override
    public boolean isExists(Long id) {
        return categoryDao.existsById(id);
    }

    @Override
    public void delete(Long id) {
        if (!categoryDao.deleteById(id)) {
            throw new NotFoundException("Category " + id + " not found");
        }
    }
}