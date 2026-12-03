package com.MoneyTracker.demo.controllers;

import com.MoneyTracker.demo.services.TransactionService;
import com.MoneyTracker.demo.domain.dto.TransactionDto;
import com.MoneyTracker.demo.domain.entities.Transaction;
import com.MoneyTracker.demo.mappers.Mapper;

import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.DeleteMapping;

@RestController
public class TransactionController {

    private TransactionService transactionService;
    private Mapper<Transaction, TransactionDto> transactionMapper;

    public TransactionController(Mapper<Transaction, TransactionDto> transactionMapper,
            TransactionService transactionService) {

        this.transactionService = transactionService;
        this.transactionMapper = transactionMapper;
    }

    @GetMapping(path = "/transaction")
    public List<TransactionDto> getAll() {
        List<Transaction> transaction = transactionService.getAll();
        return transaction.stream().map(transactionMapper::mapTo).collect(Collectors.toList());
    }

    @GetMapping(path = "/transaction/{id}")
    public ResponseEntity<TransactionDto> getOne(@PathVariable("id") Long id) {
        Optional<Transaction> foundTransaction = transactionService.getById(id);
        return foundTransaction.map(transaction -> {
            TransactionDto transactionDto = transactionMapper.mapTo(transaction);
            return new ResponseEntity<>(transactionDto, HttpStatus.OK);
        }).orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @PostMapping(path = "/transaction")
    public ResponseEntity<TransactionDto> create(@RequestBody TransactionDto transactionDto) {
        Transaction transaction = transactionMapper.mapFrom(transactionDto);
        Transaction savedTransaction = transactionService.create(transaction);
        return new ResponseEntity<>(transactionMapper.mapTo(savedTransaction), HttpStatus.CREATED);
    }

    @PutMapping(path = "/transaction/{id}")
    public ResponseEntity<TransactionDto> update(
            @PathVariable("id") Long id,
            @RequestBody TransactionDto transactionDto) {

        if (!transactionService.isExists(id)) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        transactionDto.setId(id);
        Transaction transaction = transactionMapper.mapFrom(transactionDto);
        Transaction savedTransaction = transactionService.create(transaction);
        return new ResponseEntity<>(
                transactionMapper.mapTo(savedTransaction),
                HttpStatus.OK);
    }

    @DeleteMapping(path = "/transaction/{id}")
    public ResponseEntity deleteAuthor(@PathVariable("id") Long id) {
        transactionService.delete(id);
        return new ResponseEntity(HttpStatus.NO_CONTENT);
    }

}
