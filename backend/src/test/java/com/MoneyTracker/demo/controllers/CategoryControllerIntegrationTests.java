package com.MoneyTracker.demo.controllers;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.MoneyTracker.demo.TestDataUtil;
import com.MoneyTracker.demo.domain.dto.CategoryDto;
import com.MoneyTracker.demo.domain.entities.Category;
import com.MoneyTracker.demo.services.CategoryService;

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
public class CategoryControllerIntegrationTests {

        private final CategoryService categoryService;
        private final MockMvc mockMvc;
        private final JsonMapper jsonMapper = new JsonMapper();

        @Autowired
        public CategoryControllerIntegrationTests(MockMvc mockMvc, CategoryService categoryService) {
                this.mockMvc = mockMvc;
                this.categoryService = categoryService;
        }

        // Saves category A and returns the saved copy (the one with a real id).
        private Category saveCategoryA() {
                return categoryService.create(TestDataUtil.createTestCategoryA());
        }

        // Create

        @Test
        public void testThatCreateCategoryReturnsHttp201Created() throws Exception {
                String json = jsonMapper.writeValueAsString(TestDataUtil.createTestCategoryDtoA());

                mockMvc.perform(post("/api/categories")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json))
                                .andExpect(status().isCreated());
        }

        @Test
        public void testThatCreateCategoryReturnsSavedCategory() throws Exception {
                String json = jsonMapper.writeValueAsString(TestDataUtil.createTestCategoryDtoA());

                mockMvc.perform(post("/api/categories")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json))
                                .andExpect(jsonPath("$.id").isNumber())
                                .andExpect(jsonPath("$.name").value("Food"));
        }

        // List

        @Test
        public void testThatListCategoriesReturnsHttpStatus200() throws Exception {
                mockMvc.perform(get("/api/categories")
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk());
        }

        @Test
        public void testThatListCategoriesReturnsListOfCategories() throws Exception {
                saveCategoryA();

                // The response is a JSON array, so we look at element [0]
                mockMvc.perform(get("/api/categories")
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(jsonPath("$[0].id").isNumber())
                                .andExpect(jsonPath("$[0].name").value("Food"));
        }

        // Get one

        @Test
        public void testThatGetCategoryReturnsHttpStatus200WhenCategoryExists() throws Exception {
                Category saved = saveCategoryA();

                mockMvc.perform(get("/api/categories/" + saved.getId())
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk());
        }

        @Test
        public void testThatGetCategoryReturnsCategoryWhenCategoryExists() throws Exception {
                Category saved = saveCategoryA();

                mockMvc.perform(get("/api/categories/" + saved.getId())
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(jsonPath("$.id").value(saved.getId()))
                                .andExpect(jsonPath("$.name").value("Food"));
        }

        @Test
        public void testThatGetCategoryReturnsHttpStatus404WhenNoCategoryExists() throws Exception {
                mockMvc.perform(get("/api/categories/99")
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isNotFound());
        }

        // Full update (PUT)

        @Test
        public void testThatFullUpdateCategoryReturnsHttpStatus404WhenNoCategoryExists() throws Exception {
                String json = jsonMapper.writeValueAsString(TestDataUtil.createTestCategoryDtoA());

                mockMvc.perform(put("/api/categories/99")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json))
                                .andExpect(status().isNotFound());
        }

        @Test
        public void testThatFullUpdateCategoryReturnsHttpStatus200WhenCategoryExists() throws Exception {
                Category saved = saveCategoryA();
                String json = jsonMapper.writeValueAsString(TestDataUtil.createTestCategoryDtoA());

                mockMvc.perform(put("/api/categories/" + saved.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json))
                                .andExpect(status().isOk());
        }

        @Test
        public void testThatFullUpdateUpdatesExistingCategory() throws Exception {
                Category saved = saveCategoryA();

                Category categoryB = TestDataUtil.createTestCategoryB();
                categoryB.setId(saved.getId());
                String json = jsonMapper.writeValueAsString(categoryB);

                mockMvc.perform(put("/api/categories/" + saved.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json))
                                .andExpect(jsonPath("$.id").value(saved.getId()))
                                .andExpect(jsonPath("$.name").value(categoryB.getName()));
        }

        // Partial update (PATCH)

        @Test
        public void testThatPartialUpdateCategoryReturnsHttpStatus200() throws Exception {
                Category saved = saveCategoryA();

                CategoryDto dto = TestDataUtil.createTestCategoryDtoA();
                dto.setName("UPDATED");
                String json = jsonMapper.writeValueAsString(dto);

                mockMvc.perform(patch("/api/categories/" + saved.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json))
                                .andExpect(status().isOk());
        }

        @Test
        public void testThatPartialUpdateCategoryReturnsUpdatedCategory() throws Exception {
                Category saved = saveCategoryA();

                CategoryDto dto = TestDataUtil.createTestCategoryDtoA();
                dto.setName("UPDATED");
                String json = jsonMapper.writeValueAsString(dto);

                mockMvc.perform(patch("/api/categories/" + saved.getId())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(json))
                                .andExpect(jsonPath("$.id").value(saved.getId()))
                                .andExpect(jsonPath("$.name").value("UPDATED"));
        }

        // Delete

        @Test
        public void testThatDeleteCategoryReturnsHttpStatus204ForNonExistingCategory() throws Exception {
                mockMvc.perform(delete("/api/categories/999")
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isNoContent());
        }

        @Test
        public void testThatDeleteCategoryReturnsHttpStatus204ForExistingCategory() throws Exception {
                Category saved = saveCategoryA();

                mockMvc.perform(delete("/api/categories/" + saved.getId())
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isNoContent());
        }
}