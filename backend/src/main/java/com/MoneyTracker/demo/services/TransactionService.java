package com.MoneyTracker.demo.services;

import com.MoneyTracker.demo.domain.entities.Transactiona;

public interface TransactionService {

    List<Transaction> getAll();

    Transaction getById(Long id);

    Transaction create(Transaction transactiona);

    Transaction update(Long id, Transaction transactiona);

    void delete(Long id);
}
