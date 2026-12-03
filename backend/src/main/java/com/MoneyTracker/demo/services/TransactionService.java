package com.MoneyTracker.demo.services;

import java.util.List;
import java.util.Optional;

import com.MoneyTracker.demo.domain.entities.Transaction;

public interface TransactionService {

    List<Transaction> getAll();

    Optional<Transaction> getById(Long id);

    Transaction create(Transaction transactiona);

    boolean isExists(Long id);

    Transaction update(Long id, Transaction transactiona);

    void delete(Long id);
}
