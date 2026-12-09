package com.example.distribuidorapansur.DAO;

import com.example.distribuidorapansur.ConexionBD.ConnectionDataBase;
import com.example.distribuidorapansur.Model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PedidoDAO {

    public void guardar(Pedido p) throws SQLException {
        String sql = "INSERT INTO pedido VALUES (?,?,?,?,?,?,?,?,?)";
        Connection con = ConnectionDataBase.getConnection();
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setString(1, p.getCodigo());
        ps.setString(2, p.getTipo());
        ps.setInt(3, p.getCantidad());
        ps.setString(4, p.getPrioridad());
        ps.setString(5, p.getEstado());
        ps.setString(6, p.getCliente().getRut());
        ps.setString(7, "");
        ps.setString(8, "");
        ps.setBoolean(9, false);
        ps.setDouble(10, p.calcularCostoTotal());
        ps.executeUpdate();
        con.close();
    }

    public List<Pedido> listar() throws SQLException {
        List<Pedido> lista = new ArrayList<>();
        Connection con = ConnectionDataBase.getConnection();
        Statement st = con.createStatement();
        ResultSet rs = st.executeQuery("SELECT * FROM pedido");
        while (rs.next()) {
            Cliente c = new Cliente(rs.getString("rut_cliente"), "Cliente");
            Pedido p = new Pan(rs.getString("codigo"), rs.getInt("Cantidad"), rs.getString("prioridad"), c, "marraqueta", "fresco");
            p.setEstado(rs.getString("estado"));
            lista.add(p);
        }
        con.close();
        return lista;
    }

    public void cambiarEstado(String codigo, String nuevoEstado) throws SQLException {
        Connection con = ConnectionDataBase.getConnection();
        PreparedStatement ps =  con.prepareStatement("UPDATE pedido SET estado = ? WHERE codigo = ?");
        ps.setString(1, nuevoEstado);
        ps.setString(2, codigo);
        ps.executeUpdate();
        con.close();
    }


}
