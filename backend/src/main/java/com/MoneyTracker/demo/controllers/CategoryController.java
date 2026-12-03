package com.MoneyTracker.demo.controllers;

import com.MoneyTracker.demo.services.CategoryService;
import com.MoneyTracker.demo.domain.dto.CategoryDto;
import com.MoneyTracker.demo.domain.entities.Category;
import com.MoneyTracker.demo.mappers.Mapper;

import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;

@RestController
public class CategoryController {

    private CategoryService categoryService;
    private Mapper<Category, CategoryDto> categoryMapper;

    public CategoryController(Mapper<Category, CategoryDto> categoryMapper, CategoryService categoryService) {

        this.categoryService = categoryService;
        this.categoryMapper = categoryMapper;
    }

    @GetMapping(path = "/categories")
    public List<CategoryDto> getAll() {
        List<Category> categories = categoryService.getAll();
        return categories.stream().map(categoryMapper::mapTo).collect(Collectors.toList());
    }

    @GetMapping(path = "/categories/{id}")
    public ResponseEntity<CategoryDto> getOne(@PathVariable("id") Long id) {
        Optional<Category> foundCategory = categoryService.getById(id);
        return foundCategory.map(category -> {
            CategoryDto categoryDto = categoryMapper.mapTo(category);
            return new ResponseEntity<>(categoryDto, HttpStatus.OK);
        }).orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @PostMapping(path = "/category")
    public ResponseEntity<CategoryDto> create(@RequestBody CategoryDto categoryDto) {
        Category category = categoryMapper.mapFrom(categoryDto);
        Category savedCategory = categoryService.create(category);
        return new ResponseEntity<>(categoryMapper.mapTo(savedCategory), HttpStatus.CREATED);
    }

    @PutMapping(path = "/category/{id}")
    public ResponseEntity<CategoryDto> update(
            @PathVariable("id") Long id,
            @RequestBody CategoryDto categoryDto) {

        if (!categoryService.isExists(id)) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        categoryDto.setId(id);
        Category category = categoryMapper.mapFrom(categoryDto);
        Category savedCategory = categoryService.create(category);
        return new ResponseEntity<>(
                categoryMapper.mapTo(savedCategory),
                HttpStatus.OK);
    }

    @DeleteMapping(path = "/category/{id}")
    public ResponseEntity deleteAuthor(@PathVariable("id") Long id) {
        categoryService.delete(id);
        return new ResponseEntity(HttpStatus.NO_CONTENT);
    }

}
