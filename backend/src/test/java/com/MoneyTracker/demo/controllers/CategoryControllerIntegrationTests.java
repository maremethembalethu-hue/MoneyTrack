package com.MoneyTracker.demo.controllers;

import com.MoneyTracker.demo.TestDataUtil;
import com.MoneyTracker.demo.domain.dto.CategoryDto;
import com.MoneyTracker.demo.domain.entities.Category;
import com.MoneyTracker.demo.services.CategoryService;

import tools.jackson.databind.json.JsonMapper;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;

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
public class CategoryControllerIntegrationTests {

    private CategoryService categoryService;

    private MockMvc mockMvc;

    private JsonMapper jsonMapper;

    @Autowired
    public CategoryControllerIntegrationTests(MockMvc mockMvc, CategoryService categoryService) {
        this.mockMvc = mockMvc;
        this.categoryService = categoryService;
        this.jsonMapper = new JsonMapper();
    }

    @Test
    public void testThatCreateCategorySuccessfullyReturnsHttp201Created() throws Exception {
        Category testCategoryA = TestDataUtil.createTestCategoryA();
        String categoryJson = jsonMapper.writeValueAsString(testCategoryA);

        mockMvc.perform(
                MockMvcRequestBuilders.post("/category")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(categoryJson))
                .andExpect(
                        MockMvcResultMatchers.status().isCreated());
    }

    @Test
    public void testThatCreateCategorySuccessfullyReturnsSavedCategory() throws Exception {
        CategoryDto testCategoryA = TestDataUtil.createTestCategoryDtoA();
        String categoryJson = jsonMapper.writeValueAsString(testCategoryA);

        mockMvc.perform(
                MockMvcRequestBuilders.post("/category")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(categoryJson))
                .andExpect(
                        MockMvcResultMatchers.jsonPath("$.id").isNumber())
                .andExpect(
                        MockMvcResultMatchers.jsonPath("$.name").value("Food"));
    }

    @Test
    public void testThatListCategorysReturnsHttpStatus200() throws Exception {
        mockMvc.perform(
                MockMvcRequestBuilders.get("/category")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isOk());
    }

    @Test
    public void testThatListCategorysReturnsListOfCategorys() throws Exception {
        Category testCategoryA = TestDataUtil.createTestCategoryA();
        categoryService.create(testCategoryA);

        mockMvc.perform(
                MockMvcRequestBuilders.get("/category")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(
                        MockMvcResultMatchers.jsonPath("$.id").isNumber())
                .andExpect(
                        MockMvcResultMatchers.jsonPath("$.name").value("Food"));
    }

    @Test
    public void testThatGetCategoryReturnsHttpStatus200WhenCategoryExist() throws Exception {
        Category testCategoryA = TestDataUtil.createTestCategoryA();
        categoryService.create(testCategoryA);

        mockMvc.perform(
                MockMvcRequestBuilders.get("/category/" + testCategoryA.getId())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isOk());
    }

    @Test
    public void testThatGetCategoryReturnsCategoryWhenCategoryExist() throws Exception {
        Category testCategoryA = TestDataUtil.createTestCategoryA();
        categoryService.create(testCategoryA);

        mockMvc.perform(
                MockMvcRequestBuilders.get("/category/" + testCategoryA.getId())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(
                        MockMvcResultMatchers.jsonPath("$.id").value(1))
                .andExpect(
                        MockMvcResultMatchers.jsonPath("$.name").value("Food"));
    }

    @Test
    public void testThatGetCategoryReturnsHttpStatus404WhenNoCategoryExists() throws Exception {
        mockMvc.perform(
                MockMvcRequestBuilders.get("/category/" + 99)
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isNotFound());
    }

    @Test
    public void testThatFullUpdateCategoryReturnsHttpStatus404WhenNoCategoryExists() throws Exception {
        CategoryDto testCategoryDtoA = TestDataUtil.createTestCategoryDtoA();
        String categoryDtoJson = jsonMapper.writeValueAsString(testCategoryDtoA);
        mockMvc.perform(
                MockMvcRequestBuilders.put("/category/" + 99)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(categoryDtoJson))
                .andExpect(MockMvcResultMatchers.status().isNotFound());
    }

    @Test
    public void testThatFullUpdateCategoryReturnsHttpStatus4200WhenCategoryExists() throws Exception {
        Category testCategoryA = TestDataUtil.createTestCategoryA();
        Category savedCategory = categoryService.create(testCategoryA);

        CategoryDto testCategoryDtoA = TestDataUtil.createTestCategoryDtoA();
        String categoryDtoJson = jsonMapper.writeValueAsString(testCategoryDtoA);

        mockMvc.perform(
                MockMvcRequestBuilders.put("/category/" + savedCategory.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(categoryDtoJson))
                .andExpect(MockMvcResultMatchers.status().isOk());
    }

    @Test
    public void testThatFullUpdateUpdatesExistingCategory() throws Exception {
        Category testCategoryA = TestDataUtil.createTestCategoryA();
        Category savedCategory = categoryService.create(testCategoryA);

        Category categoryDto = TestDataUtil.createTestCategoryB();
        categoryDto.setId(savedCategory.getId());

        String categoryDtoUpdateJson = jsonMapper.writeValueAsString(categoryDto);

        mockMvc.perform(
                MockMvcRequestBuilders.put("/category/" + savedCategory.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(categoryDtoUpdateJson))
                .andExpect(
                        MockMvcResultMatchers.jsonPath("$.id").value(savedCategory.getId()))
                .andExpect(
                        MockMvcResultMatchers.jsonPath("$.name").value(categoryDto.getName()));
    }

    @Test
    public void testThatPartialUpdateExistingCategoryReturnsHttpStatus20Ok() throws Exception {
        Category testCategoryA = TestDataUtil.createTestCategoryA();
        Category savedCategory = categoryService.create(testCategoryA);

        CategoryDto testCategoryDtoA = TestDataUtil.createTestCategoryDtoA();
        testCategoryDtoA.setName("UPDATED");
        String categoryDtoJson = jsonMapper.writeValueAsString(testCategoryDtoA);

        mockMvc.perform(
                MockMvcRequestBuilders.patch("/category/" + savedCategory.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(categoryDtoJson))
                .andExpect(MockMvcResultMatchers.status().isOk());
    }

    @Test
    public void testThatPartialUpdateExistingCategoryReturnsUpdatedCategory() throws Exception {
        Category testCategoryA = TestDataUtil.createTestCategoryA();
        Category savedCategory = categoryService.create(testCategoryA);

        CategoryDto testCategoryDtoA = TestDataUtil.createTestCategoryDtoA();
        testCategoryDtoA.setName("UPDATED");
        String categoryDtoJson = jsonMapper.writeValueAsString(testCategoryDtoA);

        mockMvc.perform(
                MockMvcRequestBuilders.patch("/categorys/" + savedCategory.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(categoryDtoJson))
                .andExpect(
                        MockMvcResultMatchers.jsonPath("$.id").value(savedCategory.getId()))
                .andExpect(
                        MockMvcResultMatchers.jsonPath("$.name").value("UPDATED"));
    }

    @Test
    public void testThatDeleteCategoryReturnsHttpStatus204ForNonExistingCategory() throws Exception {
        mockMvc.perform(
                MockMvcRequestBuilders.delete("/category/999")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isNoContent());
    }

    @Test
    public void testThatDeleteCategoryReturnsHttpStatus204ForExistingCategory() throws Exception {
        Category testCategoryA = TestDataUtil.createTestCategoryA();
        Category savedCategory = categoryService.create(testCategoryA);

        mockMvc.perform(
                MockMvcRequestBuilders.delete("/category/" + savedCategory.getId())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isNoContent());
    }
}
