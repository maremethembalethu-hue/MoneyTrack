package com.MoneyTracker.demo.controllers;

import com.MoneyTracker.demo.domain.dto.TransactionDto;
import com.MoneyTracker.demo.domain.entities.Transaction;
import com.MoneyTracker.demo.mappers.Mapper;
import com.MoneyTracker.demo.services.TransactionService;

import java.util.List;
import java.util.stream.Collectors;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/transactions")
public class TransactionController {

    private final TransactionService transactionService;
    private final Mapper<Transaction, TransactionDto> transactionMapper;

    public TransactionController(Mapper<Transaction, TransactionDto> transactionMapper,
            TransactionService transactionService) {
        this.transactionService = transactionService;
        this.transactionMapper = transactionMapper;
    }

    @GetMapping
    public List<TransactionDto> getAll() {
        return transactionService.getAll().stream()
                .map(transactionMapper::mapTo)
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<TransactionDto> getOne(@PathVariable("id") Long id) {
        return transactionService.getById(id)
                .map(transaction -> ResponseEntity.ok(transactionMapper.mapTo(transaction)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<TransactionDto> create(@Valid @RequestBody TransactionDto transactionDto) {
        Transaction transaction = transactionMapper.mapFrom(transactionDto);
        Transaction savedTransaction = transactionService.create(transaction);
        return new ResponseEntity<>(transactionMapper.mapTo(savedTransaction), HttpStatus.CREATED);
    }

    // PUT and PATCH share the same logic: update the existing row, never insert a
    // new one.
    @PutMapping("/{id}")
    public ResponseEntity<TransactionDto> fullUpdate(
            @PathVariable("id") Long id,
            @RequestBody TransactionDto transactionDto) {
        return updateExisting(id, transactionDto);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<TransactionDto> partialUpdate(
            @PathVariable("id") Long id,
            @RequestBody TransactionDto transactionDto) {
        return updateExisting(id, transactionDto);
    }

    // Deleting something that is already gone is fine: always answer 204.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        if (transactionService.isExists(id)) {
            transactionService.delete(id);
        }
        return ResponseEntity.noContent().build();
    }

    private ResponseEntity<TransactionDto> updateExisting(Long id, TransactionDto transactionDto) {
        if (!transactionService.isExists(id)) {
            return ResponseEntity.notFound().build();
        }
        transactionDto.setId(id);
        Transaction transaction = transactionMapper.mapFrom(transactionDto);
        Transaction updatedTransaction = transactionService.update(id, transaction);
        return ResponseEntity.ok(transactionMapper.mapTo(updatedTransaction));
    }
}