package com.MoneyTracker.demo.controllers;

import java.math.BigDecimal;
import java.math.RoundingMode;

import com.MoneyTracker.demo.domain.dto.SummaryDto;
import com.MoneyTracker.demo.domain.entities.Summary;
import com.MoneyTracker.demo.services.TransactionService;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/summary")
public class SummaryController {

    private final TransactionService transactionService;

    public SummaryController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    // GET /api/summary?year=2026&month=11
    @GetMapping
    public SummaryDto monthly(@RequestParam("year") int year, @RequestParam("month") int month) {
        Summary totals = transactionService.getMonthlySummary(year, month);

        // Subtract with BigDecimal so the balance never shows rounding noise like 0.30000000000000004
        BigDecimal income = BigDecimal.valueOf(totals.getTotalIncome()).setScale(2, RoundingMode.HALF_UP);
        BigDecimal expenses = BigDecimal.valueOf(totals.getTotalExpenses()).setScale(2, RoundingMode.HALF_UP);

        return SummaryDto.builder()
                .totalIncome(income.doubleValue())
                .totalExpenses(expenses.doubleValue())
                .netBalance(income.subtract(expenses).doubleValue())
                .build();
    }
}
