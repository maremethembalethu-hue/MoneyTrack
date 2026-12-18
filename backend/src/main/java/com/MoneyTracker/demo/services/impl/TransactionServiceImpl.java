package com.MoneyTracker.demo.services.impl;

import com.MoneyTracker.demo.services.TransactionService;
import com.MoneyTracker.demo.dao.CategoryDao;
import com.MoneyTracker.demo.dao.TransactionDao;
import com.MoneyTracker.demo.exceptions.BadRequestException;
import com.MoneyTracker.demo.exceptions.NotFoundException;
import com.MoneyTracker.demo.domain.entities.Summary;
import com.MoneyTracker.demo.domain.entities.Transaction;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class TransactionServiceImpl implements TransactionService {
    private final TransactionDao transactionDao;
    private final CategoryDao categoryDao;

    public TransactionServiceImpl(TransactionDao transactionDao, CategoryDao categoryDao) {
        this.transactionDao = transactionDao;
        this.categoryDao = categoryDao;
    }

    @Override
    public List<Transaction> getAll() {
        return transactionDao.findAll();
    }

    @Override
    public List<Transaction> getAll(String type, Long categoryId, LocalDate from, LocalDate to) {
        if (type != null && !isValidType(type)) {
            throw new BadRequestException("Type must be INCOME or EXPENSE");
        }
        if (from != null && to != null && from.isAfter(to)) {
            throw new BadRequestException("'from' date must not be after 'to' date");
        }
        return transactionDao.findAll(type, categoryId, from, to);
    }

    @Override
    public Optional<Transaction> getById(Long id) {
        return transactionDao.findById(id);
    }

    @Override
    public Transaction create(Transaction transaction) {
        validate(transaction);
        Long id = transactionDao.save(transaction);
        return getById(id).orElseThrow(() -> new NotFoundException("Transaction " + id + " not found"));
    }

    @Override
    public Transaction update(Long id, Transaction transaction) {
        transaction.setId(id);
        validate(transaction);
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
            throw new NotFoundException("Transaction " + id + " not found");
        }
    }

    @Override
    public Summary getMonthlySummary(int year, int month) {
        if (month < 1 || month > 12 || year < 1900 || year > 9999) {
            throw new BadRequestException("Month must be 1-12 and year a valid year");
        }
        LocalDate first = LocalDate.of(year, month, 1);
        return transactionDao.summarize(first, first.plusMonths(1));
    }

    // Business rules shared by create, PUT and PATCH
    private void validate(Transaction t) {
        if (t.getAmount() == null || t.getAmount() <= 0) {
            throw new BadRequestException("Amount must be greater than zero");
        }
        if (t.getType() == null || !isValidType(t.getType())) {
            throw new BadRequestException("Type must be INCOME or EXPENSE");
        }
        if (t.getCategoryId() == null || !categoryDao.existsById(t.getCategoryId())) {
            throw new NotFoundException("Category " + t.getCategoryId() + " not found");
        }
    }

    private boolean isValidType(String type) {
        return "INCOME".equals(type) || "EXPENSE".equals(type);
    }
}
