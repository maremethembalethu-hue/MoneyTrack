package com.MoneyTracker.demo.dao;

import com.MoneyTracker.demo.domain.Transaction;
import java.util.List;
import java.util.Optional;

public interface TransactionDao {

    List<Transaction> findAll();

    Optional<Transaction> findById(Long id);

    Long save(Transaction transaction); // returns generated id

    boolean update(Transaction category); // true if a row was changed

    boolean deleteById(Long id); // true if a row was deleted
}
