package com.MoneyTracker.demo.dao;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import com.MoneyTracker.demo.domain.entities.Summary;
import com.MoneyTracker.demo.domain.entities.Transaction;

public interface TransactionDao {

    List<Transaction> findAll();

    /** Any filter may be null (= not applied). Newest first. */
    List<Transaction> findAll(String type, Long categoryId, LocalDate from, LocalDate to);

    Optional<Transaction> findById(Long id);

    Long save(Transaction transaction); // returns generated id

    boolean update(Transaction transaction); // true if a row was changed

    boolean existsById(Long id);

    boolean deleteById(Long id); // true if a row was deleted

    /** Income and expense totals for fromInclusive <= date < toExclusive. */
    Summary summarize(LocalDate fromInclusive, LocalDate toExclusive);
}
