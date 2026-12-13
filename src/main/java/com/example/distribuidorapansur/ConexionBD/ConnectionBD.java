package com.example.distribuidorapansur.ConexionBD;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectionBD {
    private final static String URL = "jdbc:mysql://localhost:3306/distribuidorapansurBD";
    private final static String USUARIO = "root";
    private final static String PASSWORD = "root123";

    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, PASSWORD);
    }

    public static void
    cerrarConexion(Connection conn) {
        if(conn != null) {
            try {
                if(!conn.isClosed())
    conn.close();
            }catch (SQLException e) {
                System.err.println("Error sl cerrar conexion" + e.getMessage());
            }
        }
    }

}
