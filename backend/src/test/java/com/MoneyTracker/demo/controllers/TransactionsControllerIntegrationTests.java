package com.MoneyTracker.demo.controllers;

import com.MoneyTracker.demo.TestDataUtil;
import com.MoneyTracker.demo.domain.dto.TransactionDto;
import com.MoneyTracker.demo.domain.entities.Transaction;
import com.MoneyTracker.demo.domain.entities.Category;
import com.MoneyTracker.demo.services.TransactionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

@SpringBootTest
@ExtendWith(SpringExtension.class)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
@AutoConfigureMockMvc
public class TransactionsControllerIntegrationTests {

        private MockMvc mockMvc;

        private ObjectMapper objectMapper;

        private TransactionService transactionService;

        @Autowired
        public TransactionsControllerIntegrationTests(MockMvc mockMvc, TransactionService transactionService) {
                this.mockMvc = mockMvc;
                this.transactionService = transactionService;
                this.objectMapper = new ObjectMapper();
        }

        @Test
        public void testThatCreateTransactionReturnsHttpStatus201Created() throws Exception {
                Category category = TestDataUtil.createTestCategoryA();
                TransactionDto testTransactionA = TestDataUtil.createTestTransactionDtoA(category);
                String TransactionJson = objectMapper.writeValueAsString(testTransactionA);

                mockMvc.perform(
                                MockMvcRequestBuilders.put("/transaction")
                                                .contentType(MediaType.APPLICATION_JSON)
                                                .content(TransactionJson))
                                .andExpect(
                                                MockMvcResultMatchers.status().isCreated());
        }

        @Test
        public void testThatUpdateTransactionReturnsHttpStatus200Ok() throws Exception {
                Category category = TestDataUtil.createTestCategoryA();
                Transaction testTransactionA = TestDataUtil.createTestTransactionA(category);
                Transaction savedTransaction = TransactionService.update(
                                testTransactionA.getId(), testTransactionA);

                TransactionDto testTransactionDtoA = TestDataUtil.createTestTransactionDtoA(category);
                testTransactionDtoA.setId(savedTransaction.getId());
                String TransactionJson = objectMapper.writeValueAsString(testTransactionDtoA);

                mockMvc.perform(MockMvcRequestBuilders.put("/transaction/" + savedTransaction.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(TransactionJson))
                                .andExpect(MockMvcResultMatchers.status().isOk());
        }

        @Test
        public void testThatCreateTransactionReturnsCreatedTransaction() throws Exception {
                Category category = TestDataUtil.createTestCategoryA();
                TransactionDto testTransactionA = TestDataUtil.createTestTransactionDtoA(category);
                String transactionJson = objectMapper.writeValueAsString(testTransactionA);

                mockMvc.perform(
                                MockMvcRequestBuilders.post("/transactions")
                                                .contentType(MediaType.APPLICATION_JSON)
                                                .content(transactionJson))
                                .andExpect(MockMvcResultMatchers.status().isCreated())
                                .andExpect(MockMvcResultMatchers.jsonPath("$.description").value("Monthly Salary"))
                                .andExpect(MockMvcResultMatchers.jsonPath("$.amount").value(25000.00))
                                .andExpect(MockMvcResultMatchers.jsonPath("$.type").value("INCOME"))
                                .andExpect(MockMvcResultMatchers.jsonPath("$.categoryId").value(category.getId()));
        }

        @Test
        public void testThatUpdateTransactionReturnsUpdatedTransaction() throws Exception {
                Category category = TestDataUtil.createTestCategoryA();
                Transaction testTransactionA = TestDataUtil.createTestTransactionA(category);
                Transaction savedTransaction = TransactionService.createUpdateTransaction(
                                testTransactionA.getId(), testTransactionA);

                TransactionDto testTransactionDtoA = TestDataUtil.createTestTransactionDtoA(category);
                testTransactionDtoA.setId(savedTransaction.getId());
                testTransactionDtoA.setDescription("Going To The Movies");
                String TransactionJson = objectMapper.writeValueAsString(testTransactionDtoA);

                mockMvc.perform(
                                MockMvcRequestBuilders.put("/transaction/" + savedTransaction.getId())
                                                .contentType(MediaType.APPLICATION_JSON)
                                                .content(TransactionJson))
                                .andExpect(MockMvcResultMatchers.jsonPath("$.categoryId").value(category.getId()))
                                .andExpect(MockMvcResultMatchers.jsonPath("$.description")
                                                .value("Going To The Movies"));
        }

        @Test
        public void testThatListTransactionsReturnsHttpStatus200Ok() throws Exception {
                mockMvc.perform(
                                MockMvcRequestBuilders.get("/transaction")
                                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(
                                                MockMvcResultMatchers.status().isOk());
        }

        @Test
        public void testThatListTransactionsReturnsTransaction() throws Exception {
                Category category = TestDataUtil.createTestCategoryA();
                Transaction testTransactionA = TestDataUtil.createTestTransactionA(category);
                TransactionService.update(testTransactionA.getId(), testTransactionA);

                mockMvc.perform(
                                MockMvcRequestBuilders.get("/transaction")
                                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(MockMvcResultMatchers.jsonPath("$.categoryId").value(category.getId()))
                                .andExpect(MockMvcResultMatchers.jsonPath("$.description")
                                                .value("Going To The Movies"));
        }

        @Test
        public void testThatGetTransactionReturnsHttpStatus200OkWhenTransactionExists() throws Exception {
                Category category = TestDataUtil.createTestCategoryA();
                Transaction testTransactionA = TestDataUtil.createTestTransactionA(category);
                TransactionService.update(testTransactionA.getId(), testTransactionA);

                mockMvc.perform(
                                MockMvcRequestBuilders.get("/transaction/" + testTransactionA.getId())
                                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(
                                                MockMvcResultMatchers.status().isOk());
        }

        @Test
        public void testThatGetTransactionReturnsHttpStatus404WhenTransactionDoesntExist() throws Exception {
                Category category = TestDataUtil.createTestCategoryA();
                Transaction testTransactionA = TestDataUtil.createTestTransactionA(category);
                mockMvc.perform(
                                MockMvcRequestBuilders.get("/transaction/" + testTransactionA.getId())
                                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(
                                                MockMvcResultMatchers.status().isNotFound());
        }

        @Test
        public void testThatPartialUpdateTransactionReturnsHttpStatus200Ok() throws Exception {
                Category category = TestDataUtil.createTestCategoryA();
                Transaction testTransactionA = TestDataUtil.createTestTransactionA(category);
                TransactionService.update(testTransactionA.getId(), testTransactionA);

                TransactionDto testTransactionA = TestDataUtil.createTestTransactionDtoA(category);
                testTransactionA.setDescription("Going To The Movies");
                String TransactionJson = objectMapper.writeValueAsString(testTransactionA);

                mockMvc.perform(
                                MockMvcRequestBuilders.patch("/transaction/" + testTransactionA.getId())
                                                .contentType(MediaType.APPLICATION_JSON)
                                                .content(TransactionJson))
                                .andExpect(MockMvcResultMatchers.status().isOk());
        }

        @Test
        public void testThatPartialUpdateTransactionReturnsUpdatedTransaction() throws Exception {
                Category category = TestDataUtil.createTestCategoryA();
                Transaction testTransactionA = TestDataUtil.createTestTransactionA(category);
                TransactionService.update(testTransactionA.getId(), testTransactionA);

                TransactionDto testTransactionA = TestDataUtil.createTestTransactionDtoA(category);
                testTransactionA.setDescription("Going To The Movies");
                ;
                String TransactionJson = objectMapper.writeValueAsString(testTransactionA);

                mockMvc.perform(
                                MockMvcRequestBuilders.patch("/transaction/" + testTransactionA.getId())
                                                .contentType(MediaType.APPLICATION_JSON)
                                                .content(TransactionJson))
                                .andExpect(MockMvcResultMatchers.jsonPath("$.categoryId").value(category.getId()))
                                .andExpect(MockMvcResultMatchers.jsonPath("$.description")
                                                .value("Going To The Movies"));
        }

        @Test
        public void testThatDeleteNonExistingTransactionReturnsHttpStatus204NoContent() throws Exception {
                mockMvc.perform(
                                MockMvcRequestBuilders.delete("/transaction/100")
                                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(MockMvcResultMatchers.status().isNoContent());
        }

        @Test
        public void testThatDeleteExistingTransactionReturnsHttpStatus204NoContent() throws Exception {
                Category category = TestDataUtil.createTestCategoryA();
                Transaction testTransactionA = TestDataUtil.createTestTransactionA(category);
                TransactionService.createUpdateTransaction(testTransactionA.getId(), testTransactionA);

                mockMvc.perform(
                                MockMvcRequestBuilders.delete("/transaction/" + testTransactionA.getId())
                                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(MockMvcResultMatchers.status().isNoContent());
        }
}
