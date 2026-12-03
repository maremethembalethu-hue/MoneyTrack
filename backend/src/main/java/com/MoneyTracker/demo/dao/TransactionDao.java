package com.MoneyTracker.demo.dao;

import java.util.List;
import java.util.Optional;

import com.MoneyTracker.demo.domain.entities.Transaction;

public interface TransactionDao {

    List<Transaction> findAll();

    Optional<Transaction> findById(Long id);

    Long save(Transaction transaction); // returns generated id

    boolean update(Transaction category); // true if a row was changed

    boolean existsById(Long id);

    boolean deleteById(Long id); // true if a row was deleted
}
