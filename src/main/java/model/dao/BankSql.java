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

final class BankSql {

    private BankSql() {
    }

    static Connection open() throws SQLException {
        Connection connection = DBContext.getConnect();
        if (connection == null) {
            throw new SQLException("DBContext could not open a connection.");
        }
        return connection;
    }

    static void id(PreparedStatement statement, int parameter, BigInteger id) throws SQLException {
        statement.setBigDecimal(parameter, id == null ? null : new BigDecimal(id));
    }

    static BigInteger id(ResultSet result, String column) throws SQLException {
        String value = result.getString(column);
        return value == null ? null : new BigInteger(value);
    }

    static BigInteger insert(PreparedStatement statement) throws SQLException {
        if (statement.executeUpdate() == 1) {
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) return new BigInteger(keys.getString(1));
            }
        }
        throw new SQLException("The insert did not produce an ID.");
    }

    static LocalDateTime now() {
        return LocalDateTime.now(ZoneOffset.UTC);
    }

    static boolean duplicate(SQLException error) {
        return error.getErrorCode() == 1062 && "23000".equals(error.getSQLState());
    }

    static void rollback(Connection connection, Exception original) {
        try {
            connection.rollback();
        } catch (SQLException rollbackError) {
            original.addSuppressed(rollbackError);
        }
    }
}
