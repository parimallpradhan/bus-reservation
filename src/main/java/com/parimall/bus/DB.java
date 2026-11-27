package com.parimall.bus;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DB {
    private DB() {}
    public static Connection getConnection() throws SQLException {
        String url = System.getenv().getOrDefault("DB_URL", "jdbc:mysql://localhost:3306/bus_reservation?useSSL=false&serverTimezone=UTC");
        String user = System.getenv().getOrDefault("DB_USERNAME", "busapp");
        String password = System.getenv().getOrDefault("DB_PASSWORD", "change_me");
        return DriverManager.getConnection(url, user, password);
    }
}
