package com.MoneyTracker.demo.domain.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TransactionDto {
    private Long id;

    private String description;

    private Double amount;

    private String type;

    private Long categoryId;

    private LocalDate transactionDate;
    private LocalDateTime createdAt;

}
