import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class FinanceTrackerApp {
    // Мои DAO классы, которые я вызвал
    private UserDAO userDAO = new UserDAO();
    private ExpenseDAO expenseDAO = new ExpenseDAO(); 
    private Scanner scanner = new Scanner(System.in);
    private int currentUserId = -1; // Мой ID, когда я залогинился

    // Начинаем работу приложения тут
    public void start() {
        System.out.println("Приложение Finance Tracker (CLI) v2025");
        while (true) {
            if (currentUserId == -1) {
                // Меню, когда я не залогинен
                System.out.println("Выберите действие: (1) Войти, (2) Зарегистрироваться, (3) Выход, (4) Проверить соединение с БД");
                String choice = scanner.nextLine();
                if (choice.equals("1")) handleLogin(); 
                else if (choice.equals("2")) handleRegistration(); 
                else if (choice.equals("3")) break; 
                else if (choice.equals("4")) testDatabaseConnection();
                else System.out.println("Неверный ввод.");
            } else {
                // Меню, когда я залогинен
                System.out.println("Меню: (1) Добавить трату, (2) Посмотреть траты за месяц, (3) Выйти из аккаунта, (4) Показать все траты (отладка), (5) Добавить доход, (6) Установить/обновить бюджет, (7) Удалить трату");
                String choice = scanner.nextLine();
                if (choice.equals("1")) handleAddExpense(); 
                else if (choice.equals("2")) viewMonthlyExpenses();
                else if (choice.equals("3")) { currentUserId = -1; System.out.println("Вы вышли из аккаунта."); }
                else if (choice.equals("4")) viewAllExpenses();
                else if (choice.equals("5")) handleAddIncome();
                else if (choice.equals("6")) handleSetBudget();
                else if (choice.equals("7")) handleDeleteExpense();
                else System.out.println("Неверный ввод.");
            }
        }
    }
    
    // Запросы от пользователя, вызываем DAO и ловим ошибки (try-catch)
    
    private void handleLogin() { 
        System.out.print("Введите логин: "); String username = scanner.nextLine();
        System.out.print("Введите пароль: "); String password = scanner.nextLine();
        try {
            int userId = userDAO.loginUser(username, password);
            if (userId != -1) currentUserId = userId; // Запоминаем мой ID
            else System.out.println("❌ Неверный логин или пароль.");
        } catch (SQLException e) { System.out.println("❌ Ошибка входа: " + e.getMessage()); }
    }

    private void handleRegistration() {
        System.out.print("Придумайте логин: "); String username = scanner.nextLine();
        System.out.print("Введите email: "); String email = scanner.nextLine();
        System.out.print("Придумайте пароль: "); String password = scanner.nextLine();
        try {
            userDAO.registerUser(username, email, password); // Регистрируем
            int newUserId = userDAO.loginUser(username, password);
            if (newUserId != -1) {
                System.out.println("\n Теперь введите ваш текущий ежемесячный доход.");
                System.out.print("Введите сумму дохода: "); double amount = Double.parseDouble(scanner.nextLine());
                System.out.print("Описание дохода (например, 'Зарплата'): "); String description = scanner.nextLine();
                expenseDAO.addIncome(newUserId, amount, description); // Записываем первый доход
            }
        } catch (SQLException e) { System.out.println("❌ Ошибка регистрации: " + e.getMessage()); }
    }
    
    private void handleAddIncome() {
        System.out.print("Введите сумму дохода: "); double amount = Double.parseDouble(scanner.nextLine());
        System.out.print("Описание дохода: "); String description = scanner.nextLine();
        try {
            expenseDAO.addIncome(currentUserId, amount, description); // Добавляем доход через DAO
        } catch (SQLException e) { System.out.println("❌ Ошибка при добавлении дохода: " + e.getMessage()); }
    }

    private void handleAddExpense() {
        System.out.print("Введите сумму: "); double amount = Double.parseDouble(scanner.nextLine());
        System.out.print("Введите категорию: "); String category = scanner.nextLine();
        System.out.print("Введите описание: "); String description = scanner.nextLine();
        try {
            expenseDAO.addExpense(currentUserId, amount, category, description); // Добавляем трату через DAO
        } catch (SQLException e) { System.out.println("❌ Ошибка при добавлении траты: " + e.getMessage()); }
    }
    
    private void handleSetBudget() {
        System.out.print("Введите сумму месячного бюджета: "); double amount = Double.parseDouble(scanner.nextLine());
        try {
            expenseDAO.setMonthlyBudget(currentUserId, amount); // Ставим бюджет через DAO
        } catch (SQLException e) { System.out.println("❌ Ошибка при установке бюджета: " + e.getMessage()); }
    }
    
    private void handleDeleteExpense() { 
        System.out.print("Введите ID траты, которую хотите удалить (сначала посмотрите список трат): ");
        try {
            int expenseId = Integer.parseInt(scanner.nextLine());
            expenseDAO.deleteExpense(expenseId, currentUserId); // Удаляем через DAO
        } catch (NumberFormatException | SQLException e) {
            System.out.println("❌ Ошибка: Введите корректный ID или произошла ошибка БД."); }
    }

    private void viewMonthlyExpenses() {
        System.out.println("\n--- Ваши траты за текущий месяц ---");
        try (Connection conn = DatabaseConnectionManager.getConnection(); 
             ResultSet rs = expenseDAO.getMonthlyExpensesResultSet(currentUserId)) { 
            while (rs.next()) {
                 System.out.printf("ID %d | %s | %.2f BYN | Категория: %s | %s\n", rs.getInt("id"), rs.getDate("date"), rs.getDouble("amount"), rs.getString("category"), rs.getString("description"));
            }
        } catch (SQLException e) { System.out.println("❌ Ошибка при просмотре трат: " + e.getMessage()); }
        
        double totalExpenses = expenseDAO.calculateMonthlyExpenses(currentUserId);
        double totalIncome = expenseDAO.calculateMonthlyIncome(currentUserId);
        double monthlyBudget = expenseDAO.getMonthlyBudget(currentUserId); 

        System.out.println("-----------------------------------");
        System.out.printf("ИТОГО ДОХОДОВ за месяц: %.2f BYN\n", totalIncome);
        System.out.printf("ИТОГО ТРАТ за месяц:    %.2f BYN\n", totalExpenses);
        if (monthlyBudget > 0) {
            System.out.printf("УСТАНОВЛЕННЫЙ БЮДЖЕТ:   %.2f BYN\n", monthlyBudget);
            System.out.printf("ОСТАТОК БЮДЖЕТА:        %.2f BYN\n", monthlyBudget - totalExpenses);
        }
        System.out.printf("ОБЩИЙ БАЛАНС: %.2f BYN\n", totalIncome - totalExpenses);
        System.out.println("-----------------------------------\n");
    }
    
    private void viewAllExpenses() {
        System.out.println("\n--- Все записи ---");
        try (Connection conn = DatabaseConnectionManager.getConnection(); 
             ResultSet rs = expenseDAO.getAllExpensesResultSet()) {
            while (rs.next()) {
                System.out.printf("ID: %d | UserID: %d | Дата: %s | Сумма: %.2f | Категория: %s | Описание: %s\n", rs.getInt("id"), rs.getInt("user_id"), rs.getDate("date"), rs.getDouble("amount"), rs.getString("category"), rs.getString("description"));
            }
            System.out.println("----------------------------------------\n");
        } catch (SQLException e) { System.out.println("Ошибка: " + e.getMessage()); }
    }

    public void testDatabaseConnection() {
        System.out.println("Попытка подключения к БД...");
        try (Connection conn = DatabaseConnectionManager.getConnection()) {
            if (conn != null && !conn.isClosed()) System.out.println("Успех: Соединение с базой данных Supabase установлено!");
        } catch (SQLException e) { System.err.println("Ошибка: Не удалось подключиться к базе данных. " + e.getMessage()); }
    }
}
