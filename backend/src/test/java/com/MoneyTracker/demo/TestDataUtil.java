package com.MoneyTracker.demo;

import com.MoneyTracker.demo.domain.dto.CategoryDto;
import com.MoneyTracker.demo.domain.dto.TransactionDto;
import com.MoneyTracker.demo.domain.entities.Category;
import com.MoneyTracker.demo.domain.entities.Transaction;

import java.time.LocalDate;
import java.time.LocalDateTime;

public final class TestDataUtil {

    private TestDataUtil() {
    }

    public static Category createTestCategoryA() {
        return Category.builder()
                .name("Food")
                .build();

    }

    public static CategoryDto createTestCategoryDtoA() {
        return CategoryDto.builder()
                .name("Food")
                .build();

    }

    public static Category createTestCategoryB() {
        return Category.builder()
                .name("Transport")
                .build();

    }

    public static Category createTestCategoryC() {
        return Category.builder()
                .name("Entertainment")
                .build();

    }

    public static Transaction createTestTransactionA(final Category category) {
        Transaction transaction = Transaction.builder()
                .description("Monthly Salary")
                .amount(25000.00)
                .type("INCOME")
                .categoryId(category.getId())
                .transactionDate(LocalDate.of(2026, 12, 1))
                .createdAt(LocalDateTime.now())
                .build();

        return transaction;

    }

    public static TransactionDto createTestTransactionDtoA(final Category category) {
        TransactionDto transactionDto = TransactionDto.builder()
                .description("Monthly Salary")
                .amount(25000.00)
                .type("INCOME")
                .categoryId(category.getId())
                .transactionDate(LocalDate.of(2026, 12, 1))
                .createdAt(LocalDateTime.now())
                .build();
        return transactionDto;
    }

    public static Transaction createTestTransactionB(final Category category) {
        Transaction transaction = Transaction.builder()
                .description("Grocery Shopping")
                .amount(1500.00)
                .type("EXPENSE")
                .categoryId(category.getId())
                .transactionDate(LocalDate.of(2026, 12, 2))
                .createdAt(LocalDateTime.now())
                .build();
        return transaction;
    }

    public static Transaction createTestTransactionC(final Category category) {
        Transaction transaction = Transaction.builder()
                .description("Electricity Bill")
                .amount(850.50)
                .type("EXPENSE")
                .categoryId(category.getId())
                .transactionDate(LocalDate.of(2026, 12, 2))
                .createdAt(LocalDateTime.now())
                .build();
        return transaction;

    }

}
