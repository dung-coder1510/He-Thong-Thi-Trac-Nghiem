package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Quản lý kết nối JDBC tới cơ sở dữ liệu HeThongThiTracNghiem.
 */
public final class DBContext {

    private static final String HOST = "localhost";
    private static final String PORT = "3306";
    private static final String DB_NAME = "HeThongThiTracNghiem";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private static final String URL = "jdbc:mysql://" + HOST + ":" + PORT + "/" + DB_NAME
            + "?useSSL=false&allowPublicKeyRetrieval=true&useUnicode=true"
            + "&characterEncoding=UTF-8&serverTimezone=Asia/Ho_Chi_Minh";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("Không tìm thấy MySQL JDBC Driver.", e);
        }
    }

    private DBContext() {
    }

    /**
     * Mở kết nối mới tới MySQL/MariaDB.
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
