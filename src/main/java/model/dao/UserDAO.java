package model.dao;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

import config.DBContext;
import model.bean.User;

public class UserDAO {

    public boolean insertStudent(String username, String fullName, String passwordHash) throws SQLException {
        String sql = "INSERT INTO users (username, full_name, password_hash, role, status, created_at)"
                + " VALUES (?, ?, ?, 'STUDENT', 'ACTIVE', ?)";

        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            statement.setString(2, fullName);
            statement.setString(3, passwordHash);
            statement.setObject(4, LocalDateTime.now(ZoneOffset.UTC));
            return statement.executeUpdate() == 1;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062 && "23000".equals(e.getSQLState())) {
                return false;
            }
            throw e;
        }
    }

    public User findByUsername(String username) throws SQLException {
        String sql = "SELECT id, username, full_name, password_hash, role, status FROM users WHERE username = ?";

        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            return readUser(statement, true);
        }
    }

    public User findById(BigInteger id) throws SQLException {
        String sql = "SELECT id, username, full_name, role, status FROM users WHERE id = ?";

        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBigDecimal(1, new BigDecimal(id));
            return readUser(statement, false);
        }
    }

    private static User readUser(PreparedStatement statement, boolean includePasswordHash) throws SQLException {
        try (ResultSet result = statement.executeQuery()) {
            if (!result.next()) {
                return null;
            }

            User user = new User();
            user.setId(new BigInteger(result.getString("id")));
            user.setUsername(result.getString("username"));
            user.setFullName(result.getString("full_name"));
            user.setRole(result.getString("role"));
            user.setStatus(result.getString("status"));
            if (includePasswordHash) {
                user.setPasswordHash(result.getString("password_hash"));
            }
            return user;
        }
    }

    private static Connection openConnection() throws SQLException {
        Connection connection = DBContext.getConnect();
        if (connection == null) {
            throw new SQLException("DBContext could not open a connection.");
        }
        return connection;
    }
}
