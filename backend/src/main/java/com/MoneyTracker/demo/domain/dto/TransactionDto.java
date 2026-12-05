package com.MoneyTracker.demo.domain.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import jakarta.validation.constraints.*;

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
    @Pattern(regexp = "INCOME|EXPENSE", message = "Type must be INCOME or EXPENSE")
    private String type;

    private Long categoryId;
    @NotNull(message = "Transaction date is required")
    private LocalDate transactionDate;
    private LocalDateTime createdAt;

}
