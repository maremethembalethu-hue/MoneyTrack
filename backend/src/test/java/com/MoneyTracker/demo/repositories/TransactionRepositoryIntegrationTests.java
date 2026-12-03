package com.MoneyTracker.demo.repositories;

import com.MoneyTracker.demo.TestDataUtil;
import com.MoneyTracker.demo.domain.entities.Category;
import com.MoneyTracker.demo.domain.entities.Transaction;
import com.MoneyTracker.demo.dao.TransactionDao;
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
public class TransactionRepositoryIntegrationTests {

    private TransactionDao underTest;

    @Autowired
    public TransactionRepositoryIntegrationTests(TransactionDao underTest) {
        this.underTest = underTest;
    }

    @Test
    public void testThatTransactionCanBeCreatedAndRecalled() {
        Category category = TestDataUtil.createTestCategoryA();
        Transaction transaction = TestDataUtil.createTestTransactionA(category);
        underTest.save(transaction);
        Optional<Transaction> result = underTest.findById(transaction.getCategoryId());
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(transaction);
    }

    @Test
    public void testThatMultipleTransactionCanBeCreatedAndRecalled() {
        Category category = TestDataUtil.createTestCategoryA();

        Transaction transactionA = TestDataUtil.createTestTransactionA(category);
        underTest.save(transactionA);

        Transaction transactionB = TestDataUtil.createTestTransactionB(category);
        underTest.save(transactionB);

        Transaction transactionC = TestDataUtil.createTestTransactionC(category);
        underTest.save(transactionC);

        Iterable<Transaction> result = underTest.findAll();
        assertThat(result)
                .hasSize(3)
                .containsExactly(transactionA, transactionB, transactionC);
    }

    @Test
    public void testThatTransactionCanBeUpdated() {
        Category category = TestDataUtil.createTestCategoryA();

        Transaction transactionA = TestDataUtil.createTestTransactionA(category);
        underTest.save(transactionA);

        transactionA.setDescription("Going To The Movies");
        underTest.save(transactionA);

        Optional<Transaction> result = underTest.findById(transactionA.getCategoryId());
        assertThat(result).isPresent();
        assertThat(result.get()).isEqualTo(transactionA);
    }

    @Test
    public void testThatTransactionCanBeDeleted() {
        Category category = TestDataUtil.createTestCategoryA();

        Transaction transactionA = TestDataUtil.createTestTransactionA(category);
        underTest.save(transactionA);

        underTest.deleteById(transactionA.getCategoryId());

        Optional<Transaction> result = underTest.findById(transactionA.getCategoryId());
        assertThat(result).isEmpty();
    }
}
