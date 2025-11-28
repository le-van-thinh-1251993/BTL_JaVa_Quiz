package bin.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DBConnection {
    // Đường dẫn database SQLite (file quiz.db nằm cùng thư mục chạy Main)
    private static final String DB_URL = "jdbc:sqlite:quiz.db";

    /**
     * Kết nối tới database
     */
    public static Connection getConnection() throws SQLException {
        try {
            // Nạp driver SQLite (bắt buộc khi chạy trên VS Code)
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            System.err.println("❌ Không tìm thấy driver SQLite! Hãy kiểm tra file sqlite-jdbc.jar trong thư mục lib/");
            e.printStackTrace();
        }

        // Trả về kết nối
        return DriverManager.getConnection(DB_URL);
    }

    /**
     * Tạo bảng nếu chưa có (gọi 1 lần trong Main)
     */
    public static void initDB() {
        String createQuestionTable = "CREATE TABLE IF NOT EXISTS Question ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "question TEXT NOT NULL,"
                + "optionA TEXT NOT NULL,"
                + "optionB TEXT NOT NULL,"
                + "optionC TEXT NOT NULL,"
                + "optionD TEXT NOT NULL,"
                + "correctAnswer CHAR(1) NOT NULL"
                + ");";

        String createResultTable = "CREATE TABLE IF NOT EXISTS Result ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "username TEXT,"
                + "score INTEGER,"
                + "total INTEGER,"
                + "examDate TEXT"
                + ");";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.execute(createQuestionTable);
            stmt.execute(createResultTable);

            System.out.println("✅ Database và bảng đã sẵn sàng!");

        } catch (SQLException e) {
            System.err.println("❌ Lỗi khi khởi tạo database:");
            e.printStackTrace();
        }
    }
}
