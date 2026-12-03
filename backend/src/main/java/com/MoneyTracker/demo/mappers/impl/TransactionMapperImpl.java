package com.MoneyTracker.demo.mappers.impl;

import com.MoneyTracker.demo.domain.dto.TransactionDto;
import com.MoneyTracker.demo.domain.entities.Transaction;
import com.MoneyTracker.demo.mappers.Mapper;

import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Component;

@Component
public class TransactionMapperImpl implements Mapper<Transaction, TransactionDto> {

    private final ModelMapper modelMapper;

    public TransactionMapperImpl(final ModelMapper modelMapper) {
        this.modelMapper = modelMapper;
    }

    @Override
    public TransactionDto mapTo(Transaction transaction) {
        return modelMapper.map(transaction, TransactionDto.class);
    }

    @Override
    public Transaction mapFrom(TransactionDto transactionDto) {
        return modelMapper.map(transactionDto, Transaction.class);
    }
}
