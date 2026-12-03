package com.MoneyTracker.demo.repositories;

import com.MoneyTracker.demo.TestDataUtil;
import com.MoneyTracker.demo.domain.entities.Category;
import com.MoneyTracker.demo.dao.CategoryDao;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ExtendWith(SpringExtension.class)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
public class CategoryRepositoryIntegrationTests {

    private CategoryDao underTest;

    @Autowired
    public CategoryRepositoryIntegrationTests(CategoryDao underTest) {
        this.underTest = underTest;
    }

    @Test
    public void testThatCategoryCanBeCreatedAndRecalled() {
        Category category = TestDataUtil.createTestCategoryA();
        underTest.save(category);
        Optional<Category> result = underTest.findById(category.getId());
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(category);
    }

    @Test
    public void testThatMultipleCategoryCanBeCreatedAndRecalled() {
        Category categoryA = TestDataUtil.createTestCategoryA();
        underTest.save(categoryA);
        Category categoryB = TestDataUtil.createTestCategoryB();
        underTest.save(categoryB);
        Category categoryC = TestDataUtil.createTestCategoryC();
        underTest.save(categoryC);

        Iterable<Category> result = underTest.findAll();
        assertThat(result)
                .hasSize(3).containsExactly(categoryA, categoryB, categoryC);
    }

    @Test
    public void testThatCategoryCanBeUpdated() {
        Category categoryA = TestDataUtil.createTestCategoryA();
        underTest.save(categoryA);
        categoryA.setName("UPDATED");
        underTest.save(categoryA);
        Optional<Category> result = underTest.findById(categoryA.getId());
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(categoryA);
    }

    @Test
    public void testThatCategoryCanBeDeleted() {
        Category categoryA = TestDataUtil.createTestCategoryA();
        underTest.save(categoryA);
        underTest.deleteById(categoryA.getId());
        Optional<Category> result = underTest.findById(categoryA.getId());
        assertThat(result).isEmpty();
    }

    // @Test
    // public void testThatGetCategorysWithAgeLessThan() {
    // Category testCategoryAEntity = TestDataUtil.createTestCategoryA();
    // underTest.save(testCategoryAEntity);
    // Category testCategoryBEntity = TestDataUtil.createTestCategoryB();
    // underTest.save(testCategoryBEntity);
    // Category testCategoryCEntity = TestDataUtil.createTestCategoryC();
    // underTest.save(testCategoryCEntity);

    // Iterable<Category> result = underTest.ageLessThan(50);
    // assertThat(result).containsExactly(testCategoryBEntity, testCategoryCEntity);
    // }

    // @Test
    // public void testThatGetCategorysWithAgeGreaterThan() {
    // Category testCategoryAEntity = TestDataUtil.createTestCategoryA();
    // underTest.save(testCategoryAEntity);
    // Category testCategoryBEntity = TestDataUtil.createTestCategoryB();
    // underTest.save(testCategoryBEntity);
    // Category testCategoryCEntity = TestDataUtil.createTestCategoryC();
    // underTest.save(testCategoryCEntity);

    // Iterable<Category> result = underTest.findCategorysWithAgeGreaterThan(50);
    // assertThat(result).containsExactly(testCategoryAEntity);
    // }

}
