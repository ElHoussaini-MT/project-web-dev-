package com.stadiumeats.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * ConnectionFactory — Singleton (thread-safe, double-checked locking).
 * Loads db.properties from the classpath.
 * Environment variables (DB_URL, DB_USERNAME, DB_PASSWORD) take priority
 * over db.properties values when present (e.g. in Docker).
 */
public class ConnectionFactory {

    private static volatile ConnectionFactory instance;

    private final String url;
    private final String username;
    private final String password;

    private ConnectionFactory() {
        Properties props = new Properties();
        try (InputStream is = getClass().getClassLoader().getResourceAsStream("db.properties")) {
            if (is == null) {
                throw new ExceptionInInitializerError("db.properties not found on classpath");
            }
            props.load(is);
        } catch (IOException e) {
            throw new ExceptionInInitializerError("Failed to load db.properties: " + e.getMessage());
        }

        // Environment variables take priority over db.properties
        this.url      = System.getenv("DB_URL")      != null ? System.getenv("DB_URL")      : props.getProperty("db.url");
        this.username = System.getenv("DB_USERNAME")  != null ? System.getenv("DB_USERNAME")  : props.getProperty("db.username");
        this.password = System.getenv("DB_PASSWORD")  != null ? System.getenv("DB_PASSWORD")  : props.getProperty("db.password");

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new ExceptionInInitializerError("MySQL JDBC driver not found: " + e.getMessage());
        }
    }

    public static ConnectionFactory getInstance() {
        if (instance == null) {
            synchronized (ConnectionFactory.class) {
                if (instance == null) {
                    instance = new ConnectionFactory();
                }
            }
        }
        return instance;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }
}
