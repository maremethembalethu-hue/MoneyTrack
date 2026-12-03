package com.MoneyTracker.demo.services.impl;

import com.MoneyTracker.demo.services.TransactionService;
import com.MoneyTracker.demo.dao.TransactionDao;
import com.MoneyTracker.demo.exception.NotFoundException;
import com.MoneyTracker.demo.domain.entities.Transaction;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class TransactionServiceImpl implements TransactionService {
    private final TransactionDao transactionDao;

    public TransactionServiceImpl(TransactionDao transactionDao) {
        this.transactionDao = transactionDao;
    }

    @Override
    public List<Transaction> getAll() {
        return transactionDao.findAll();
    }

    @Override
    public Optional<Transaction> getById(Long id) {
        return transactionDao.findById(id);
    }

    @Override
    public Transaction create(Transaction transaction) {
        Long id = transactionDao.save(transaction);
        return getById(id).orElseThrow(() -> new NotFoundException("Transaction " + id + " not found"));
    }

    @Override
    public Transaction update(Long id, Transaction transaction) {
        transaction.setId(id);
        if (!transactionDao.update(transaction)) {
            throw new NotFoundException("Transaction " + id + " not found");
        }
        return getById(id).orElseThrow(() -> new NotFoundException("Transaction " + id + " not found"));
    }

    @Override
    public boolean isExists(Long id) {
        return transactionDao.existsById(id);
    }

    @Override
    public void delete(Long id) {
        if (!transactionDao.deleteById(id)) {
            throw new NotFoundException("transaction " + id + " not found");
        }
    }
}