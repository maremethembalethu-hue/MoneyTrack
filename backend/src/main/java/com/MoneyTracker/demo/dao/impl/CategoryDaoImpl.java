package com.MoneyTracker.demo.dao.impl;

import com.MoneyTracker.demo.dao.CategoryDao;
import com.MoneyTracker.demo.domain.entities.Category;

import java.sql.ResultSet;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class CategoryDaoImpl implements CategoryDao {

    public static class CategoryRowMapper implements RowMapper<Category> {

        @Override
        public Category mapRow(ResultSet rs, int rowNum) throws SQLException {
            return Category.builder().id(rs.getLong("id")).name(rs.getString("name")).build();
        }

    }

    private final JdbcTemplate jdbcTemplate;

    public CategoryDaoImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Category> findAll() {
        return jdbcTemplate.query("SELECT id, name FROM categories ORDER BY name", new CategoryRowMapper());

    }

    @Override
    public Optional<Category> findById(Long id) {
        List<Category> results = jdbcTemplate
                .query("SELECT id, name FROM categories WHERE id = ?", new CategoryRowMapper(), id);

        return results.stream().findFirst();
    }

    @Override
    public Long save(Category category) {

        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement preparedStatement = connection.prepareStatement(
                    "INSERT INTO categories (name) VALUES (?)",
                    new String[] { "id" });
            preparedStatement.setString(1, category.getName());
            return preparedStatement;
        }, keyHolder);
        return keyHolder.getKey().longValue();
    }

    @Override
    public boolean existsById(Long id) {

        String sql = "SELECT EXISTS (SELECT 1 FROM categories WHERE id = ?)";

        Boolean exists = jdbcTemplate.queryForObject(
                sql,
                Boolean.class,
                id);

        return Boolean.TRUE.equals(exists);
    }

    @Override
    public boolean update(Category category) {
        int rows = jdbcTemplate.update(
                "UPDATE categories SET name = ? WHERE id = ?",
                category.getName(), category.getId());
        return rows > 0;
    }

    @Override
    public boolean deleteById(Long id) {
        return jdbcTemplate.update("DELETE FROM categories WHERE id = ?", id) > 0;
    }

    @Override
    public boolean existsByName(String name, Long excludeId) {
        Boolean exists = jdbcTemplate.queryForObject(
                "SELECT EXISTS (SELECT 1 FROM categories WHERE LOWER(name) = LOWER(?) AND id <> ?)",
                Boolean.class,
                name, excludeId == null ? -1L : excludeId);
        return Boolean.TRUE.equals(exists);
    }

    @Override
    public long countTransactions(Long categoryId) {
        Long count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM transactions WHERE category_id = ?",
                Long.class,
                categoryId);
        return count == null ? 0 : count;
    }

}
