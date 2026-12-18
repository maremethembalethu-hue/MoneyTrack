package com.MoneyTracker.demo.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SummaryDto {
    private Double totalIncome;
    private Double totalExpenses;
    private Double netBalance;
}
