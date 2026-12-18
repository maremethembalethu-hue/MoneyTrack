package com.MoneyTracker.demo.controllers;

import com.MoneyTracker.demo.domain.dto.TransactionDto;
import com.MoneyTracker.demo.domain.entities.Transaction;
import com.MoneyTracker.demo.exceptions.NotFoundException;
import com.MoneyTracker.demo.mappers.Mapper;
import com.MoneyTracker.demo.services.TransactionService;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;
    private final Mapper<Transaction, TransactionDto> transactionMapper;

    public TransactionController(Mapper<Transaction, TransactionDto> transactionMapper,
            TransactionService transactionService) {
        this.transactionService = transactionService;
        this.transactionMapper = transactionMapper;
    }

    // All filters are optional and can be combined: ?type=EXPENSE&categoryId=1&from=2026-11-01&to=2026-11-30
    @GetMapping
    public List<TransactionDto> getAll(
            @RequestParam(name = "type", required = false) String type,
            @RequestParam(name = "categoryId", required = false) Long categoryId,
            @RequestParam(name = "from", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(name = "to", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to) {
        String cleanType = (type == null || type.isBlank()) ? null : type.trim().toUpperCase();
        return transactionService.getAll(cleanType, categoryId, from, to).stream()
                .map(transactionMapper::mapTo)
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public TransactionDto getOne(@PathVariable("id") Long id) {
        return transactionService.getById(id)
                .map(transactionMapper::mapTo)
                .orElseThrow(() -> new NotFoundException("Transaction " + id + " not found"));
    }

    @PostMapping
    public ResponseEntity<TransactionDto> create(@Valid @RequestBody TransactionDto transactionDto) {
        transactionDto.setId(null);        // the database decides the id
        transactionDto.setCreatedAt(null); // the server decides when it was created
        Transaction transaction = transactionMapper.mapFrom(transactionDto);
        Transaction savedTransaction = transactionService.create(transaction);
        return new ResponseEntity<>(transactionMapper.mapTo(savedTransaction), HttpStatus.CREATED);
    }

    // PUT replaces the whole transaction, so every field is required.
    @PutMapping("/{id}")
    public ResponseEntity<TransactionDto> fullUpdate(
            @PathVariable("id") Long id,
            @Valid @RequestBody TransactionDto transactionDto) {
        if (!transactionService.isExists(id)) {
            throw new NotFoundException("Transaction " + id + " not found");
        }
        transactionDto.setId(id);
        Transaction transaction = transactionMapper.mapFrom(transactionDto);
        Transaction updated = transactionService.update(id, transaction);
        return ResponseEntity.ok(transactionMapper.mapTo(updated));
    }

    // PATCH changes only the fields that are sent; everything else keeps its value.
    @PatchMapping("/{id}")
    public ResponseEntity<TransactionDto> partialUpdate(
            @PathVariable("id") Long id,
            @RequestBody TransactionDto changes) {
        Transaction existing = transactionService.getById(id)
                .orElseThrow(() -> new NotFoundException("Transaction " + id + " not found"));

        if (changes.getDescription() != null) existing.setDescription(changes.getDescription());
        if (changes.getAmount() != null) existing.setAmount(changes.getAmount());
        if (changes.getType() != null) existing.setType(changes.getType());
        if (changes.getCategoryId() != null) existing.setCategoryId(changes.getCategoryId());
        if (changes.getTransactionDate() != null) existing.setTransactionDate(changes.getTransactionDate());

        Transaction updated = transactionService.update(id, existing);
        return ResponseEntity.ok(transactionMapper.mapTo(updated));
    }

    // Deleting something that is already gone is fine: always answer 204.
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") Long id) {
        if (transactionService.isExists(id)) {
            transactionService.delete(id);
        }
        return ResponseEntity.noContent().build();
    }
}
