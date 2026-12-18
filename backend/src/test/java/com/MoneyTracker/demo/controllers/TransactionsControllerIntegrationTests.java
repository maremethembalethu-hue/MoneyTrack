package com.MoneyTracker.demo.controllers;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.MoneyTracker.demo.TestDataUtil;
import com.MoneyTracker.demo.domain.dto.TransactionDto;
import com.MoneyTracker.demo.domain.entities.Category;
import com.MoneyTracker.demo.domain.entities.Transaction;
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

@SpringBootTest
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
@AutoConfigureMockMvc
public class TransactionsControllerIntegrationTests {

        private final MockMvc mockMvc;
        private final TransactionService transactionService;
        private final CategoryService categoryService;
        private final JsonMapper jsonMapper = new JsonMapper();

        @Autowired
        public TransactionsControllerIntegrationTests(
                        MockMvc mockMvc,
                        TransactionService transactionService,
                        CategoryService categoryService) {
                this.mockMvc = mockMvc;
                this.transactionService = transactionService;
                this.categoryService = categoryService;
        }

        // A transaction needs a category that really exists in the database,
        // so we save one first and use the saved copy (it has an id).
        private Category saveCategory() {
                return categoryService.create(TestDataUtil.createTestCategoryA());
        }

        private Transaction saveTransaction(Category category) {
                return transactionService.create(TestDataUtil.createTestTransactionA(category));
        }

        // Create

        @Test
        public void testThatCreateTransactionReturnsHttpStatus201Created() throws Exception {
                Category category = saveCategory();
                String json = jsonMapper.writeValueAsString(TestDataUtil.createTestTransactionDtoA(category));

                mockMvc.perform(post("/api/transactions")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json))
                                .andExpect(status().isCreated());
        }

        @Test
        public void testThatCreateTransactionReturnsCreatedTransaction() throws Exception {
                Category category = saveCategory();
                String json = jsonMapper.writeValueAsString(TestDataUtil.createTestTransactionDtoA(category));

                mockMvc.perform(post("/api/transactions")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.id").isNumber())
                                .andExpect(jsonPath("$.description").value("Monthly Salary"))
                                .andExpect(jsonPath("$.amount").value(25000.00))
                                .andExpect(jsonPath("$.type").value("INCOME"))
                                .andExpect(jsonPath("$.categoryId").value(category.getId()));
        }

        // List

        @Test
        public void testThatListTransactionsReturnsHttpStatus200Ok() throws Exception {
                mockMvc.perform(get("/api/transactions")
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk());
        }

        @Test
        public void testThatListTransactionsReturnsTransaction() throws Exception {
                Category category = saveCategory();
                saveTransaction(category);

                // The response is a JSON array, so we look at element [0]
                mockMvc.perform(get("/api/transactions")
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(jsonPath("$[0].categoryId").value(category.getId()))
                                .andExpect(jsonPath("$[0].description").value("Monthly Salary"));
        }

        // Get one

        @Test
        public void testThatGetTransactionReturnsHttpStatus200OkWhenTransactionExists() throws Exception {
                Transaction saved = saveTransaction(saveCategory());

                mockMvc.perform(get("/api/transactions/" + saved.getId())
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk());
        }

        @Test
        public void testThatGetTransactionReturnsHttpStatus404WhenTransactionDoesntExist() throws Exception {
                mockMvc.perform(get("/api/transactions/999")
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isNotFound());
        }

        // Full update (PUT)

        @Test
        public void testThatUpdateTransactionReturnsHttpStatus200Ok() throws Exception {
                Category category = saveCategory();
                Transaction saved = saveTransaction(category);

                TransactionDto dto = TestDataUtil.createTestTransactionDtoA(category);
                dto.setId(saved.getId());
                String json = jsonMapper.writeValueAsString(dto);

                mockMvc.perform(put("/api/transactions/" + saved.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json))
                                .andExpect(status().isOk());
        }

        @Test
        public void testThatUpdateTransactionReturns404WhenTransactionDoesntExist() throws Exception {
                Category category = saveCategory();
                String json = jsonMapper.writeValueAsString(TestDataUtil.createTestTransactionDtoA(category));

                mockMvc.perform(put("/api/transactions/999")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json))
                                .andExpect(status().isNotFound());
        }

        @Test
        public void testThatUpdateTransactionReturnsUpdatedTransaction() throws Exception {
                Category category = saveCategory();
                Transaction saved = saveTransaction(category);

                TransactionDto dto = TestDataUtil.createTestTransactionDtoA(category);
                dto.setId(saved.getId());
                dto.setDescription("Going To The Movies");
                String json = jsonMapper.writeValueAsString(dto);

                mockMvc.perform(put("/api/transactions/" + saved.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json))
                                .andExpect(jsonPath("$.id").value(saved.getId()))
                                .andExpect(jsonPath("$.categoryId").value(category.getId()))
                                .andExpect(jsonPath("$.description").value("Going To The Movies"));
        }

        // Partial update (PATCH)

        @Test
        public void testThatPartialUpdateTransactionReturnsHttpStatus200Ok() throws Exception {
                Category category = saveCategory();
                Transaction saved = saveTransaction(category);

                TransactionDto dto = TestDataUtil.createTestTransactionDtoA(category);
                dto.setDescription("Going To The Movies");
                String json = jsonMapper.writeValueAsString(dto);

                mockMvc.perform(patch("/api/transactions/" + saved.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json))
                                .andExpect(status().isOk());
        }

        @Test
        public void testThatPartialUpdateTransactionReturnsUpdatedTransaction() throws Exception {
                Category category = saveCategory();
                Transaction saved = saveTransaction(category);

                TransactionDto dto = TestDataUtil.createTestTransactionDtoA(category);
                dto.setDescription("Going To The Movies");
                String json = jsonMapper.writeValueAsString(dto);

                mockMvc.perform(patch("/api/transactions/" + saved.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json))
                                .andExpect(jsonPath("$.id").value(saved.getId()))
                                .andExpect(jsonPath("$.categoryId").value(category.getId()))
                                .andExpect(jsonPath("$.description").value("Going To The Movies"));
        }

        // Delete

        @Test
        public void testThatDeleteNonExistingTransactionReturnsHttpStatus204NoContent() throws Exception {
                mockMvc.perform(delete("/api/transactions/100")
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isNoContent());
        }

        @Test
        public void testThatDeleteExistingTransactionReturnsHttpStatus204NoContent() throws Exception {
                Transaction saved = saveTransaction(saveCategory());

                mockMvc.perform(delete("/api/transactions/" + saved.getId())
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isNoContent());
        }
}