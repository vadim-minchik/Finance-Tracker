import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class ExpenseDAO {

    // Добавляем запись о трате
    public void addExpense(int userId, double amount, String category, String description) throws SQLException {
        String sql = "INSERT INTO expenses(user_id, amount, category, description) VALUES(?, ?, ?, ?)";
        try (Connection conn = DatabaseConnectionManager.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId); pstmt.setDouble(2, amount); pstmt.setString(3, category); pstmt.setString(4, description);
            pstmt.executeUpdate();
        }
    }
    
    // Добавляем запись о доходе
    public void addIncome(int userId, double amount, String description) throws SQLException {
        String sql = "INSERT INTO income(user_id, amount, description) VALUES(?, ?, ?)";
        try (Connection conn = DatabaseConnectionManager.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId); pstmt.setDouble(2, amount); pstmt.setString(3, description);
            pstmt.executeUpdate();
        }
    }
    
    // Удаляем трату по ее ID
    public void deleteExpense(int expenseId, int userId) throws SQLException {
        String sql = "DELETE FROM expenses WHERE id = ? AND user_id = ?"; // Важно: удаляем только свою трату!
        try (Connection conn = DatabaseConnectionManager.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, expenseId); pstmt.setInt(2, userId);
            pstmt.executeUpdate();
        }
    }
    
    // Считаем общие траты за месяц
    public double calculateMonthlyExpenses(int userId) {
        String sql = "SELECT COALESCE(SUM(amount), 0) AS total FROM expenses WHERE user_id = ? AND date >= date_trunc('month', current_date)";
        return executeBalanceQuery(userId, sql);
    }

    // Считаем общие доходы за месяц
    public double calculateMonthlyIncome(int userId) {
        String sql = "SELECT COALESCE(SUM(amount), 0) AS total FROM income WHERE user_id = ? AND date >= date_trunc('month', current_date)";
        return executeBalanceQuery(userId, sql);
    }
    
    // Вспомогательный метод для подсчета сумм
    private double executeBalanceQuery(int userId, String sql) {
        try (Connection conn = DatabaseConnectionManager.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getDouble("total");
        } catch (SQLException e) { /* не обрабатываем здесь, ловим в приложении */ }
        return 0.0;
    }
    
    // Ставим или обновляем бюджет на месяц
    public void setMonthlyBudget(int userId, double amount) throws SQLException {
        String currentMonthYear = java.time.YearMonth.now().toString();
        // Прикольный запрос: если бюджет уже есть, он обновится, если нет — добавится
        String sql = "INSERT INTO budgets (user_id, month_year, budget_amount) VALUES (?, ?, ?) ON CONFLICT (user_id, month_year) DO UPDATE SET budget_amount = EXCLUDED.budget_amount";
        try (Connection conn = DatabaseConnectionManager.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId); pstmt.setString(2, currentMonthYear); pstmt.setDouble(3, amount);
            pstmt.executeUpdate();
        }
    }

    // Смотрим, какой у меня бюджет на этот месяц
    public double getMonthlyBudget(int userId) {
        String currentMonthYear = java.time.YearMonth.now().toString();
        String sql = "SELECT budget_amount FROM budgets WHERE user_id = ? AND month_year = ?";
        try (Connection conn = DatabaseConnectionManager.getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, userId); pstmt.setString(2, currentMonthYear);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getDouble("budget_amount");
        } catch (SQLException e) { /* не обрабатываем здесь */ }
        return 0.0; // Если бюджета нет, то ноль
    }

    // Получаем список всех трат за месяц, чтобы показать их
    public ResultSet getMonthlyExpensesResultSet(int userId) throws SQLException {
         String sql = "SELECT id, date, amount, category, description FROM expenses WHERE user_id = ? AND date >= date_trunc('month', current_date) ORDER BY date DESC";
         Connection conn = DatabaseConnectionManager.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql);
         pstmt.setInt(1, userId);
         return pstmt.executeQuery();
    }
    
    // Получаем вообще все траты (для отладки)
    public ResultSet getAllExpensesResultSet() throws SQLException {
        String sql = "SELECT id, user_id, date, amount, category, description FROM expenses ORDER BY id DESC";
        Connection conn = DatabaseConnectionManager.getConnection();
        Statement stmt = conn.createStatement();
        return stmt.executeQuery(sql); // Тоже не забыть закрыть Connection снаружи
    }
}
