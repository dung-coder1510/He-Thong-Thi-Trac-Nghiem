package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBContext {
    private static final String HOST = "localhost";
    private static final String PORT = "3306";
    private static final String DB_NAME = "student_quiz"; // Đổi tên DB của bạn
    private static final String USER = "root";                    // Username MySQL
    private static final String PASSWORD = "";       // Password MySQL

    private static final String URL = "jdbc:mysql://" + HOST + ":" + PORT + "/" + DB_NAME 
            + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

    public static Connection getConnect() {
        Connection conn = null;
        try {
            // Nạp Driver cho MySQL phiên bản 8.x trở lên
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            System.err.println("Không tìm thấy MySQL Driver!");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("Lỗi kết nối cơ sở dữ liệu!");
            e.printStackTrace();
        }
        return conn;
    }
}