package com.MoneyTracker.demo.services.impl;

import com.MoneyTracker.demo.services.CategoryService;
import com.MoneyTracker.demo.dao.CategoryDao;
import com.MoneyTracker.demo.exceptions.ConflictException;
import com.MoneyTracker.demo.exceptions.NotFoundException;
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
        category.setName(category.getName().trim());
        ensureNameIsFree(category.getName(), null);
        Long id = categoryDao.save(category);
        return getById(id)
                .orElseThrow(() -> new NotFoundException("Category " + id + " not found"));
    }

    @Override
    public Category update(Long id, Category category) {
        category.setId(id);
        category.setName(category.getName().trim());
        ensureNameIsFree(category.getName(), id);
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
        long used = categoryDao.countTransactions(id);
        if (used > 0) {
            throw new ConflictException("This category is used by " + used
                    + (used == 1 ? " transaction" : " transactions")
                    + " and cannot be deleted. Delete or move those transactions first.");
        }
        if (!categoryDao.deleteById(id)) {
            throw new NotFoundException("Category " + id + " not found");
        }
    }

    private void ensureNameIsFree(String name, Long excludeId) {
        if (categoryDao.existsByName(name, excludeId)) {
            throw new ConflictException("A category named '" + name + "' already exists");
        }
    }
}
