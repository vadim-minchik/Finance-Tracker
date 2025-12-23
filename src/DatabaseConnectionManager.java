import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnectionManager {
    // Мои данные от Supabase
	private static final String URL = "jdbc:postgresql://aws-1-eu-west-2.pooler.supabase.com:5432/postgres";
    private static final String USER = "postgres.fcdecvaqfxndqwytxban";
    private static final String PASSWORD = "!Z1z2z3z4z";

    // Метод, который дает соединение с базой, когда нужно
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("org.postgresql.Driver"); // Загружаем драйвер Postgres
        } catch (ClassNotFoundException e) {
            System.err.println("Ошибка: Драйвер PostgreSQL JDBC не найден!");
            throw new SQLException("PostgreSQL driver not found.", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD); // Отдаем готовое соединение
    }
}
