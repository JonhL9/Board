package com.example.demo.persistence.config;

import  java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import lombok.NoArgsConstructor;
import static lombok.AccessLevel.PRIVATE;

@NoArgsConstructor(access = PRIVATE)
public final class connectionConfig {
    public static Connection getConnection() throws SQLException {
        var user = "";
        var password = "";
        var connection = DriverManager.getConnection("jdbc:mysql://localhost/board", user, password);
        connection.setAutoCommit(false);
        return connection;
    };
}
