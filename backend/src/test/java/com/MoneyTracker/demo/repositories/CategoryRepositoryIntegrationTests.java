package com.MoneyTracker.demo.repositories;

import static org.assertj.core.api.Assertions.assertThat;

import com.MoneyTracker.demo.TestDataUtil;
import com.MoneyTracker.demo.dao.CategoryDao;
import com.MoneyTracker.demo.domain.entities.Category;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
public class CategoryRepositoryIntegrationTests {

    private final CategoryDao underTest;

    @Autowired
    public CategoryRepositoryIntegrationTests(CategoryDao underTest) {
        this.underTest = underTest;
    }

    // dao.save() returns the generated id but does not put it on the object,
    // so every test copies it back with setId().
    private Category saveCategory(Category category) {
        Long id = underTest.save(category);
        category.setId(id);
        return category;
    }

    @Test
    public void testThatCategoryCanBeCreatedAndRecalled() {
        Category category = saveCategory(TestDataUtil.createTestCategoryA());

        Optional<Category> result = underTest.findById(category.getId());

        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(category);
    }

    @Test
    public void testThatMultipleCategoryCanBeCreatedAndRecalled() {
        Category categoryA = saveCategory(TestDataUtil.createTestCategoryA());
        Category categoryB = saveCategory(TestDataUtil.createTestCategoryB());
        Category categoryC = saveCategory(TestDataUtil.createTestCategoryC());

        List<Category> result = underTest.findAll();

        // findAll() sorts by name, not by insert order, so we ignore the order.
        assertThat(result)
                .hasSize(3)
                .containsExactlyInAnyOrder(categoryA, categoryB, categoryC);
    }

    @Test
    public void testThatCategoryCanBeUpdated() {
        Category category = saveCategory(TestDataUtil.createTestCategoryA());

        category.setName("UPDATED");
        boolean updated = underTest.update(category); // update(), not save(): save() would insert a new row

        Optional<Category> result = underTest.findById(category.getId());

        assertThat(updated).isTrue();
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(category);
    }

    @Test
    public void testThatCategoryCanBeDeleted() {
        Category category = saveCategory(TestDataUtil.createTestCategoryA());

        boolean deleted = underTest.deleteById(category.getId());

        assertThat(deleted).isTrue();
        assertThat(underTest.findById(category.getId())).isEmpty();
    }
}