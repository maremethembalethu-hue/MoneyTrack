package com.MoneyTracker.demo.domain.entities;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Totals for a period, calculated by the database (SUM ... GROUP BY). */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Summary {
    private double totalIncome;
    private double totalExpenses;
}
