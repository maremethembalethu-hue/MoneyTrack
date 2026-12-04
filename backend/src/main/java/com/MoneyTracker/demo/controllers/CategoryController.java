package com.MoneyTracker.demo.controllers;

import com.MoneyTracker.demo.domain.dto.CategoryDto;
import com.MoneyTracker.demo.domain.entities.Category;
import com.MoneyTracker.demo.mappers.Mapper;
import com.MoneyTracker.demo.services.CategoryService;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/categories")
public class CategoryController {

    private final CategoryService categoryService;
    private final Mapper<Category, CategoryDto> categoryMapper;

    public CategoryController(Mapper<Category, CategoryDto> categoryMapper, CategoryService categoryService) {
        this.categoryService = categoryService;
        this.categoryMapper = categoryMapper;
    }

    @GetMapping
    public List<CategoryDto> getAll() {
        return categoryService.getAll().stream()
                .map(categoryMapper::mapTo)
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoryDto> getOne(@PathVariable("id") Long id) {
        return categoryService.getById(id)
                .map(category -> ResponseEntity.ok(categoryMapper.mapTo(category)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<CategoryDto> create(@RequestBody CategoryDto categoryDto) {
        Category category = categoryMapper.mapFrom(categoryDto);
        Category savedCategory = categoryService.create(category);
        return new ResponseEntity<>(categoryMapper.mapTo(savedCategory), HttpStatus.CREATED);
    }

    // PUT and PATCH share the same logic: update the existing row, never insert a
    // new one.
    @PutMapping("/{id}")
    public ResponseEntity<CategoryDto> fullUpdate(
            @PathVariable("id") Long id,
            @RequestBody CategoryDto categoryDto) {
        return updateExisting(id, categoryDto);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<CategoryDto> partialUpdate(
            @PathVariable("id") Long id,
            @RequestBody CategoryDto categoryDto) {
        return updateExisting(id, categoryDto);
    }

    // Deleting something that is already gone is fine: always answer 204.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        if (categoryService.isExists(id)) {
            categoryService.delete(id);
        }
        return ResponseEntity.noContent().build();
    }

    private ResponseEntity<CategoryDto> updateExisting(Long id, CategoryDto categoryDto) {
        if (!categoryService.isExists(id)) {
            return ResponseEntity.notFound().build();
        }
        categoryDto.setId(id);
        Category category = categoryMapper.mapFrom(categoryDto);
        Category updatedCategory = categoryService.update(id, category);
        return ResponseEntity.ok(categoryMapper.mapTo(updatedCategory));
    }
}