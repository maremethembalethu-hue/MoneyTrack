package com.MoneyTracker.demo.controllers;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.MoneyTracker.demo.TestDataUtil;
import com.MoneyTracker.demo.domain.dto.CategoryDto;
import com.MoneyTracker.demo.domain.dto.TransactionDto;
import com.MoneyTracker.demo.domain.entities.Category;
import com.MoneyTracker.demo.services.CategoryService;
import com.MoneyTracker.demo.services.TransactionService;

import tools.jackson.databind.json.JsonMapper;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;

/** Filters, monthly summary, validation (400), missing category (404) and conflicts (409). */
@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
@AutoConfigureMockMvc
public class ApiBehaviourIntegrationTests {

    private final MockMvc mockMvc;
    private final TransactionService transactionService;
    private final CategoryService categoryService;
    private final JsonMapper jsonMapper = new JsonMapper();

    @Autowired
    public ApiBehaviourIntegrationTests(
            MockMvc mockMvc,
            TransactionService transactionService,
            CategoryService categoryService) {
        this.mockMvc = mockMvc;
        this.transactionService = transactionService;
        this.categoryService = categoryService;
    }

    private Category saveCategory() {
        return categoryService.create(TestDataUtil.createTestCategoryA());
    }

    // --- Validation ---

    @Test
    public void testThatCreateTransactionWithoutDescriptionReturns400() throws Exception {
        Category category = saveCategory();
        TransactionDto dto = TestDataUtil.createTestTransactionDtoA(category);
        dto.setDescription("  ");

        mockMvc.perform(post("/api/transactions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    public void testThatCreateTransactionWithZeroAmountReturns400() throws Exception {
        Category category = saveCategory();
        TransactionDto dto = TestDataUtil.createTestTransactionDtoA(category);
        dto.setAmount(0.0);

        mockMvc.perform(post("/api/transactions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    public void testThatCreateTransactionWithUnknownCategoryReturns404() throws Exception {
        Category missing = Category.builder().id(999L).name("Ghost").build();
        TransactionDto dto = TestDataUtil.createTestTransactionDtoA(missing);

        mockMvc.perform(post("/api/transactions")
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(dto)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Category 999 not found"));
    }

    @Test
    public void testThatCreateCategoryWithBlankNameReturns400() throws Exception {
        mockMvc.perform(post("/api/categories")
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(CategoryDto.builder().name(" ").build())))
                .andExpect(status().isBadRequest());
    }

    // --- Conflicts ---

    @Test
    public void testThatDuplicateCategoryNameReturns409() throws Exception {
        saveCategory();

        mockMvc.perform(post("/api/categories")
                .contentType(MediaType.APPLICATION_JSON)
                .content(jsonMapper.writeValueAsString(CategoryDto.builder().name("food").build())))
                .andExpect(status().isConflict());
    }

    @Test
    public void testThatDeletingCategoryThatHasTransactionsReturns409() throws Exception {
        Category category = saveCategory();
        transactionService.create(TestDataUtil.createTestTransactionA(category));

        mockMvc.perform(delete("/api/categories/" + category.getId()))
                .andExpect(status().isConflict());
    }

    // --- Filters ---

    @Test
    public void testThatTransactionsCanBeFilteredByType() throws Exception {
        Category category = saveCategory();
        transactionService.create(TestDataUtil.createTestTransactionA(category)); // INCOME
        transactionService.create(TestDataUtil.createTestTransactionB(category)); // EXPENSE

        mockMvc.perform(get("/api/transactions").param("type", "EXPENSE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].type").value("EXPENSE"));
    }

    @Test
    public void testThatTransactionsCanBeFilteredByDateRange() throws Exception {
        Category category = saveCategory();
        transactionService.create(TestDataUtil.createTestTransactionA(category)); // 2026-12-01
        transactionService.create(TestDataUtil.createTestTransactionB(category)); // 2026-12-02

        mockMvc.perform(get("/api/transactions").param("from", "2026-12-02").param("to", "2026-12-31"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].description").value("Grocery Shopping"));
    }

    @Test
    public void testThatInvalidTypeFilterReturns400() throws Exception {
        mockMvc.perform(get("/api/transactions").param("type", "BANANA"))
                .andExpect(status().isBadRequest());
    }

    // --- Summary ---

    @Test
    public void testThatMonthlySummaryAddsUpIncomeAndExpenses() throws Exception {
        Category category = saveCategory();
        transactionService.create(TestDataUtil.createTestTransactionA(category)); // +25000.00
        transactionService.create(TestDataUtil.createTestTransactionB(category)); // -1500.00
        transactionService.create(TestDataUtil.createTestTransactionC(category)); // -850.50

        mockMvc.perform(get("/api/summary").param("year", "2026").param("month", "12"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalIncome").value(25000.0))
                .andExpect(jsonPath("$.totalExpenses").value(2350.5))
                .andExpect(jsonPath("$.netBalance").value(22649.5));
    }

    @Test
    public void testThatMonthlySummaryIsZeroForAnEmptyMonth() throws Exception {
        mockMvc.perform(get("/api/summary").param("year", "2025").param("month", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalIncome").value(0.0))
                .andExpect(jsonPath("$.netBalance").value(0.0));
    }

    @Test
    public void testThatSummaryWithInvalidMonthReturns400() throws Exception {
        mockMvc.perform(get("/api/summary").param("year", "2026").param("month", "13"))
                .andExpect(status().isBadRequest());
    }
}
