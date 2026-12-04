package com.MoneyTracker.demo.dao.impl;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import com.MoneyTracker.demo.dao.TransactionDao;
import com.MoneyTracker.demo.domain.entities.Transaction;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Component;

@Component
public class TransactionDaoImpl implements TransactionDao {

    public static class TransactionRowMapper implements RowMapper<Transaction> {

        @Override
        public Transaction mapRow(ResultSet rs, int rowNum) throws SQLException {

            return Transaction.builder()
                    .id(rs.getLong("id"))
                    .description(rs.getString("description"))
                    .amount(rs.getDouble("amount"))
                    .type(rs.getString("type"))
                    .transactionDate(rs.getDate("transaction_date").toLocalDate())
                    .categoryId(rs.getLong("category_id"))
                    .createdAt(rs.getTimestamp("created_at").toLocalDateTime())
                    .build();
        }
    }

    private final JdbcTemplate jdbcTemplate;

    public TransactionDaoImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Transaction> findAll() {

        return jdbcTemplate.query(
                "SELECT id, description, amount, type, transaction_date, category_id, created_at " +
                        "FROM transactions ORDER BY id",
                new TransactionRowMapper());
    }

    @Override
    public Optional<Transaction> findById(Long id) {

        List<Transaction> results = jdbcTemplate.query(
                "SELECT id, description, amount, type, transaction_date, category_id, created_at " +
                        "FROM transactions WHERE id = ?",
                new TransactionRowMapper(),
                id);

        return results.stream().findFirst();
    }

    @Override
    public Long save(Transaction transaction) {

        // created_at is NOT NULL and the table has no default for it,
        // so we always send a value: the one on the object, or "now" if it is missing.
        String sql = "INSERT INTO transactions " +
                "(description, amount, type, transaction_date, category_id, created_at) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        LocalDateTime createdAt = transaction.getCreatedAt() != null
                ? transaction.getCreatedAt()
                : LocalDateTime.now();

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbcTemplate.update(connection -> {

            PreparedStatement ps = connection.prepareStatement(sql, new String[] { "id" });

            ps.setString(1, transaction.getDescription());
            ps.setDouble(2, transaction.getAmount());
            ps.setString(3, transaction.getType());
            ps.setDate(4, java.sql.Date.valueOf(transaction.getTransactionDate()));
            ps.setLong(5, transaction.getCategoryId());
            ps.setTimestamp(6, Timestamp.valueOf(createdAt));

            return ps;

        }, keyHolder);

        return ((Number) keyHolder.getKeys().get("id")).longValue();
    }

    @Override
    public boolean update(Transaction transaction) {

        // created_at is deliberately not updated: it records when the row was first
        // made.
        String sql = "UPDATE transactions SET " +
                "description = ?, amount = ?, type = ?, transaction_date = ?, category_id = ? " +
                "WHERE id = ?";

        int rows = jdbcTemplate.update(
                sql,
                transaction.getDescription(),
                transaction.getAmount(),
                transaction.getType(),
                java.sql.Date.valueOf(transaction.getTransactionDate()),
                transaction.getCategoryId(),
                transaction.getId());

        return rows > 0;
    }

    @Override
    public boolean existsById(Long id) {

        String sql = "SELECT EXISTS (SELECT 1 FROM transactions WHERE id = ?)";

        Boolean exists = jdbcTemplate.queryForObject(
                sql,
                Boolean.class,
                id);

        return Boolean.TRUE.equals(exists);
    }

    @Override
    public boolean deleteById(Long id) {

        return jdbcTemplate.update(
                "DELETE FROM transactions WHERE id = ?",
                id) > 0;
    }

}