package com.example.distribuidorapansur.ConexionBD;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectionDataBase {
    private final static String URL = "jdbc:mysql://localhost:3306/DistribuidoraPanSur";
    private final static String USUARIO = "root";
    private final static String PASSWORD = "root";

    public static Connection getConnection() throws SQLException, ClassNotFoundException {
        return DriverManager.getConnection(URL, USUARIO, PASSWORD);
    }

}
