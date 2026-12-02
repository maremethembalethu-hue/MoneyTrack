package com.MoneyTracker.demo;

import com.MoneyTracker.demo.domain.dto.CategoryDto;
import com.MoneyTracker.demo.domain.dto.TransactionDto;
import com.MoneyTracker.demo.domain.entities.Category;
import com.MoneyTracker.demo.domain.entities.Transaction;

public final class TestDataUtil {

    private TestDataUtil() {
    }

    public static Category createTestCategoryA() {
        Category category = Category.builder()
                .name("Food")
                .build();

    }

    public static Category createTestCategoryB() {
        Category category = Category.builder()
                .name("Transport")
                .build();

    }

    public static Category createTestCategoryC() {
        Category category = Category.builder()
                .name("Entertainment")
                .build();

    }

    public static Transaction createTestTransactionA() {
        Transaction transaction = Transaction.builder()
                .description("Monthly Salary")
                .amount(25000.00)
                .type("INCOME")
                .categoryId(1L)
                .transactionDate(LocalDate.of(2026, 12, 1))
                .createdAt(LocalDateTime.now())
                .build();

    }

    public static Transaction createTestTransactionB() {
        Transaction transaction = Transaction.builder()
                .description("Grocery Shopping")
                .amount(1500.00)
                .type("EXPENSE")
                .categoryId(2L)
                .transactionDate(LocalDate.of(2026, 12, 2))
                .createdAt(LocalDateTime.now())
                .build();

    }

    public static Transaction createTestTransactionC() {
        Transaction transaction = Transaction.builder()
                .description("Electricity Bill")
                .amount(850.50)
                .type("EXPENSE")
                .categoryId(3L)
                .transactionDate(LocalDate.of(2026, 12, 2))
                .createdAt(LocalDateTime.now())
                .build();

    }

}
