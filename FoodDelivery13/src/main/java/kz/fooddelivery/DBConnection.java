package kz.fooddelivery;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final DBConnection instance =
            new DBConnection();

    private DBConnection() {
    }

    public static DBConnection getInstance() {
        return instance;
    }

    public static Connection getConnection()
            throws SQLException {
        return getInstance().connect();
    }

    private Connection connect() throws SQLException {
        return DriverManager.getConnection(
                "jdbc:postgresql://localhost:5432/food_delivery_db",
                "postgres",
                System.getenv("DB_PASSWORD")
        );
    }
}