package com.MoneyTracker.demo.services;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.MoneyTracker.demo.domain.entities.Summary;
import com.MoneyTracker.demo.domain.entities.Transaction;

public interface TransactionService {

    List<Transaction> getAll();

    List<Transaction> getAll(String type, Long categoryId, LocalDate from, LocalDate to);

    Optional<Transaction> getById(Long id);

    Transaction create(Transaction transaction);

    boolean isExists(Long id);

    Transaction update(Long id, Transaction transaction);

    void delete(Long id);

    Summary getMonthlySummary(int year, int month);
}
