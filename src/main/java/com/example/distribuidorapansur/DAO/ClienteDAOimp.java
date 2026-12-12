package com.example.distribuidorapansur.DAO;

import com.example.distribuidorapansur.Model.Enum.TipoLocal;
import com.example.distribuidorapansur.Model.Cliente;
import com.example.distribuidorapansur.ConexionBD.ConnectionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAOimp implements ClienteDAO {
    @Override
    public boolean insertar(Cliente c) throws SQLException {
        String sql = "INSERT INTO clientes (rut, nombre_comercial, tipo_local, telefono) VALUES (?, ?, ?, ?)";
        try (Connection conn = ConnectionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getRut());
            ps.setString(2, c.getNombreComercial());
            ps.setString(3, c.getTipoLocal().name());
            ps.setString(4, c.getTelefono());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public List<Cliente> listarTodos() throws SQLException {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT id_cliente, rut, nombre_comercial, tipo_local, telefono FROM clientes ORDER BY nombre_comercial";
        try (Connection conn = ConnectionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Cliente(
                        rs.getInt("id_cliente"),
                        rs.getString("rut"),
                        rs.getString("nombre_comercial"),
                        TipoLocal.valueOf(rs.getString("tipo_local")),
                        rs.getString("telefono")
                ));
            }
        }
        return lista;
    }

    @Override
    public boolean eliminar(int idCliente) throws SQLException {
        String sql = "DELETE FROM clientes WHERE id_cliente = ?";
        try (Connection conn = ConnectionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idCliente);
            return ps.executeUpdate() > 0;
        }
    }
}
