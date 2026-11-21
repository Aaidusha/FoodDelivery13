package kz.fooddelivery;

import java.math.BigDecimal;
import java.sql.*;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final String[] TABLES = {"restaurants", "dishes", "customers", "orders", "deliveries"};

    public static void main(String[] args) {
        while (true) {
            System.out.println("\n=== ТАМАҚ ЖЕТКІЗУ ҚЫЗМЕТІ ===");
            System.out.println("1. Мейрамханалар  2. Тағамдар  3. Клиенттер  4. Тапсырыстар  5. Жеткізулер  0. Шығу");
            int tableChoice = number("Кесте: ");
            if (tableChoice == 0) break;
            if (tableChoice < 1 || tableChoice > 5) { System.out.println("Қате таңдау!"); continue; }
            String table = TABLES[tableChoice - 1];
            System.out.println("1. Қосу (CREATE)  2. Барлығын көру (READ)  3. ID бойынша іздеу  4. Өзгерту (UPDATE)  5. Жою (DELETE)  0. Артқа");
            int action = number("Операция: ");
            try {
                switch (action) {
                    case 1 -> create(table);
                    case 2 -> read(table, null);
                    case 3 -> read(table, number("ID: "));
                    case 4 -> update(table);
                    case 5 -> delete(table);
                    case 0 -> { }
                    default -> System.out.println("Қате таңдау!");
                }
            } catch (SQLException e) {
                System.out.println("SQL қатесі: " + e.getMessage());
            }
        }
        System.out.println("Бағдарлама аяқталды.");
    }

    private static int number(String prompt) {
        while (true) {
            System.out.print(prompt);
            try { return Integer.parseInt(scanner.nextLine().trim()); }
            catch (NumberFormatException e) { System.out.println("Бүтін сан енгізіңіз."); }
        }
    }
    private static String input(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
    private static BigDecimal price(String prompt) {
        while (true) {
            try { return new BigDecimal(input(prompt)); }
            catch (NumberFormatException e) { System.out.println("Дұрыс баға енгізіңіз."); }
        }
    }
    private static void execute(String sql, Object... params) throws SQLException {
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) statement.setObject(i + 1, params[i]);
            int count = statement.executeUpdate();
            System.out.println("Өңделген жазба саны: " + count);
        }
    }
    private static void create(String table) throws SQLException {
        switch (table) {
            case "restaurants" -> execute("INSERT INTO restaurants(name,address) VALUES (?,?)", input("Атауы: "), input("Мекенжайы: "));
            case "dishes" -> execute("INSERT INTO dishes(restaurant_id,name,price) VALUES (?,?,?)", number("Мейрамхана ID: "), input("Тағам: "), price("Бағасы: "));
            case "customers" -> execute("INSERT INTO customers(full_name,phone) VALUES (?,?)", input("Аты-жөні: "), input("Телефон: "));
            case "orders" -> execute("INSERT INTO orders(customer_id,dish_id,quantity) VALUES (?,?,?)", number("Клиент ID: "), number("Тағам ID: "), number("Саны: "));
            case "deliveries" -> execute("INSERT INTO deliveries(order_id,delivery_address,status) VALUES (?,?,?)", number("Тапсырыс ID: "), input("Жеткізу мекенжайы: "), input("Мәртебесі: "));
        }
    }
    private static void read(String table, Integer id) throws SQLException {
        String sql = "SELECT * FROM " + table + (id == null ? " ORDER BY id" : " WHERE id = ?");
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            if (id != null) statement.setInt(1, id);
            try (ResultSet results = statement.executeQuery()) {
                ResultSetMetaData meta = results.getMetaData();
                int count = 0;
                while (results.next()) {
                    count++;
                    StringBuilder row = new StringBuilder();
                    for (int i = 1; i <= meta.getColumnCount(); i++) {
                        if (i > 1) row.append(" | ");
                        row.append(meta.getColumnLabel(i)).append(": ").append(results.getString(i));
                    }
                    System.out.println(row);
                }
                if (count == 0) System.out.println("Жазба табылмады.");
            }
        }
    }
    private static void update(String table) throws SQLException {
        int id = number("Өзгертілетін ID: ");
        switch (table) {
            case "restaurants" -> execute("UPDATE restaurants SET name=?, address=? WHERE id=?", input("Жаңа атауы: "), input("Жаңа мекенжайы: "), id);
            case "dishes" -> execute("UPDATE dishes SET restaurant_id=?, name=?, price=? WHERE id=?", number("Мейрамхана ID: "), input("Жаңа тағам атауы: "), price("Жаңа баға: "), id);
            case "customers" -> execute("UPDATE customers SET full_name=?, phone=? WHERE id=?", input("Жаңа аты-жөні: "), input("Жаңа телефон: "), id);
            case "orders" -> execute("UPDATE orders SET customer_id=?, dish_id=?, quantity=? WHERE id=?", number("Клиент ID: "), number("Тағам ID: "), number("Саны: "), id);
            case "deliveries" -> execute("UPDATE deliveries SET order_id=?, delivery_address=?, status=? WHERE id=?", number("Тапсырыс ID: "), input("Жаңа мекенжай: "), input("Жаңа мәртебе: "), id);
        }
    }
    private static void delete(String table) throws SQLException {
        int id = number("Жойылатын ID: ");
        execute("DELETE FROM " + table + " WHERE id=?", id);
    }
}