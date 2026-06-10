package ru.mikro.animeplayer.dao;

import ru.mikro.animeplayer.database.DatabaseConfig;
import ru.mikro.animeplayer.model.User;

import java.sql.*;

/**
 * Реализация UserDAO для MySQL.
 */
public class UserDAOImpl implements UserDAO {

    private final Connection connection;

    public UserDAOImpl() throws SQLException {
        this.connection = DatabaseConfig.getInstance().getConnection();
    }

    @Override
    public User authenticate(String username, String password) throws SQLException {
        // Добавляем выборку колонки 'role' в SQL-запрос
        String sql = "SELECT id, username, password_hash, email, role FROM users WHERE username = ? AND password_hash = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.setString(2, password);

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                User user = new User();
                user.setId(rs.getInt("id"));
                user.setUsername(rs.getString("username"));
                user.setEmail(rs.getString("email"));
                user.setRole(rs.getString("role")); // ЧИТАЕМ ДОБАВЛЕННУЮ РОЛЬ
                return user;
            }
        }
        return null;
    }

    @Override
    public boolean register(String username, String password, String email) throws SQLException {
        // Мы прописали DEFAULT 'user' для колонки role на уровне БД (на Шаге 1 ранее),
        // поэтому этот запрос при вставке автоматически назначит роль 'user' новому пользователю!
        String sql = "INSERT INTO users (username, password_hash, email) VALUES (?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.setString(2, password);
            stmt.setString(3, email);

            return stmt.executeUpdate() > 0;

        } catch (SQLIntegrityConstraintViolationException e) {
            return false;
        }
    }
}