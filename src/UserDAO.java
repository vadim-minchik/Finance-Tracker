import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Base64;

public class UserDAO {

    // Делаем пароль безопасным, чтобы его никто не украл
    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return Base64.getEncoder().encodeToString(md.digest(password.getBytes()));
        } catch (NoSuchAlgorithmException e) { throw new RuntimeException("Ошибка хеширования пароля", e); }
    }

    // Регистрируем нового чувака в таблице users
    public void registerUser(String username, String email, String password) throws SQLException {
        String sql = "INSERT INTO users (username, email, password_hash) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnectionManager.getConnection(); // Берем коннект из менеджера
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username); pstmt.setString(2, email); pstmt.setString(3, hashPassword(password));
            pstmt.executeUpdate(); // Записываем в базу
        }
    }
    
    // Проверяем логин и пароль
    public int loginUser(String username, String password) throws SQLException {
        String sql = "SELECT id, password_hash FROM users WHERE username = ?";
        try (Connection conn = DatabaseConnectionManager.getConnection(); // Берем коннект
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next() && rs.getString("password_hash").equals(hashPassword(password))) {
                return rs.getInt("id"); // Отдаем его ID, если все ок
            }
        }
        return -1; // Если не нашли или пароль не тот, отдаем -1
    }
}
