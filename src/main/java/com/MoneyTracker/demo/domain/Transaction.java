package com.MoneyTracker.demo.domain;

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
public class Transaction {

    private Long id;

    private String description;

    private Double amount;

    private String type;

    private LocalDate transactionDate;
    private LocalDateTime createdAt;

    private Category category;

}

// public class TransactionEntity {

// @Id
// @GeneratedValue(strategy = GenerationType.IDENTITY)
// private Long id;

// private String description;

// private Double amount;

// private String type;

// private LocalDate transactionDate;

// @ManyToOne
// @JoinColumn(name = "category_id")
// private CategoryEntity category;

// private LocalDateTime createdAt;
// }