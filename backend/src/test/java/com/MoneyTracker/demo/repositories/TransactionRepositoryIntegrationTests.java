package com.MoneyTracker.demo.repositories;

import static org.assertj.core.api.Assertions.assertThat;

import com.MoneyTracker.demo.TestDataUtil;
import com.MoneyTracker.demo.dao.CategoryDao;
import com.MoneyTracker.demo.dao.TransactionDao;
import com.MoneyTracker.demo.domain.entities.Category;
import com.MoneyTracker.demo.domain.entities.Transaction;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
public class TransactionRepositoryIntegrationTests {

    private final TransactionDao underTest;
    private final CategoryDao categoryDao;

    @Autowired
    public TransactionRepositoryIntegrationTests(TransactionDao underTest, CategoryDao categoryDao) {
        this.underTest = underTest;
        this.categoryDao = categoryDao;
    }

    // A transaction points at a category row, so the category must be saved first.
    // dao.save() returns the generated id but does not put it on the object,
    // so we copy it back with setId().
    private Category saveCategory() {
        Category category = TestDataUtil.createTestCategoryA();
        category.setId(categoryDao.save(category));
        return category;
    }

    private Transaction saveTransaction(Transaction transaction) {
        transaction.setId(underTest.save(transaction));
        return transaction;
    }

    @Test
    public void testThatTransactionCanBeCreatedAndRecalled() {
        Category category = saveCategory();
        Transaction transaction = saveTransaction(TestDataUtil.createTestTransactionA(category));

        Optional<Transaction> result = underTest.findById(transaction.getId());

        assertThat(result).isPresent();
        // createdAt is filled in by the database, so it never matches the test object
        assertThat(result.get())
                .usingRecursiveComparison()
                .ignoringFields("createdAt")
                .isEqualTo(transaction);
    }

    @Test
    public void testThatMultipleTransactionCanBeCreatedAndRecalled() {
        Category category = saveCategory();
        Transaction transactionA = saveTransaction(TestDataUtil.createTestTransactionA(category));
        Transaction transactionB = saveTransaction(TestDataUtil.createTestTransactionB(category));
        Transaction transactionC = saveTransaction(TestDataUtil.createTestTransactionC(category));

        List<Transaction> result = underTest.findAll(); // ordered by id

        assertThat(result)
                .hasSize(3)
                .usingRecursiveFieldByFieldElementComparatorIgnoringFields("createdAt")
                .containsExactly(transactionA, transactionB, transactionC);
    }

    @Test
    public void testThatTransactionCanBeUpdated() {
        Category category = saveCategory();
        Transaction transaction = saveTransaction(TestDataUtil.createTestTransactionA(category));

        transaction.setDescription("Going To The Movies");
        boolean updated = underTest.update(transaction); // update(), not save(): save() would insert a new row

        Optional<Transaction> result = underTest.findById(transaction.getId());

        assertThat(updated).isTrue();
        assertThat(result).isPresent();
        assertThat(result.get())
                .usingRecursiveComparison()
                .ignoringFields("createdAt")
                .isEqualTo(transaction);
    }

    @Test
    public void testThatTransactionCanBeDeleted() {
        Category category = saveCategory();
        Transaction transaction = saveTransaction(TestDataUtil.createTestTransactionA(category));

        boolean deleted = underTest.deleteById(transaction.getId());

        assertThat(deleted).isTrue();
        assertThat(underTest.findById(transaction.getId())).isEmpty();
    }
}