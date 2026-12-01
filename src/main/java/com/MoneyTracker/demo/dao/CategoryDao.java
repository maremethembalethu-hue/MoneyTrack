package com.MoneyTracker.demo.dao;

import com.MoneyTracker.demo.domain.Category;
import java.util.List;
import java.util.Optional;

public interface CategoryDao {

    List<Category> findAll();

    Optional<Category> findById(Long id);

    Long save(Category category); // returns generated id

    boolean update(Category category); // true if a row was changed

    boolean deleteById(Long id); // true if a row was deleted
}