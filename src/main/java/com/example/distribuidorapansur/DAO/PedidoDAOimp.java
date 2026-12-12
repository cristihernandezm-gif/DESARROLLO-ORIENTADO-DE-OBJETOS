package com.example.distribuidorapansur.DAO;

import com.example.distribuidorapansur.Model.*;
import com.example.distribuidorapansur.Model.Enum.*;
import com.example.distribuidorapansur.ConexionBD.ConnectionBD;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PedidoDAOimp implements PedidoDAO {

    @Override
    public boolean insertar(Pedido p) throws SQLException {
        String sql = "    INSERT INTO pedidos (\n" +
                     "    codigo, cantidad, prioridad, estado, tipo_pedido,\n" +
                     "    tipo_harina, peso_saco, variedad_pan, formato_pan,\n" +
                     "    categoria_reposteria, requiere_cadena_frio, id_cliente\n" +
                     ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)\n";

        try (Connection conn = ConnectionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            asignarParametros(ps, p);
            return ps.executeUpdate() > 0; // Verificación de filas afectadas (IE 3.3.1)
        }
    }

    @Override
    public List<Pedido> listarTodos() throws SQLException {
        List<Pedido> lista = new ArrayList<>();
        String sql = "SELECT p.*, c.rut, c.nombre_comercial, c.tipo_local, c.telefono\n" +
                     "FROM pedidos p\n" +
                     "INNER JOIN clientes c ON p.id_cliente = c.id_cliente\n" +
                     "ORDER BY p.id_pedido DESC\n";

        try (Connection conn = ConnectionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Cliente cliente = new Cliente(
                        rs.getInt("id_cliente"),
                        rs.getString("rut"),
                        rs.getString("nombre_comercial"),
                        TipoLocal.valueOf(rs.getString("tipo_local")),
                        rs.getString("telefono")
                );

                int idPedido = rs.getInt("id_pedido");
                String codigo = rs.getString("codigo");
                int cantidad = rs.getInt("cantidad");
                PrioridadDespacho prioridad = PrioridadDespacho.valueOf(rs.getString("prioridad"));
                EstadoPedido estado = EstadoPedido.valueOf(rs.getString("estado"));
                String tipo = rs.getString("tipo_pedido");

                Pedido pedido = switch (tipo) {
                    case "HARINA" -> new PedidoHarina(
                            idPedido, codigo, cantidad, prioridad, estado, cliente,
                            TipoHarina.valueOf(rs.getString("tipo_harina")),
                            rs.getInt("peso_saco")
                    );
                    case "PAN" -> new PedidoPan(
                            idPedido, codigo, cantidad, prioridad, estado, cliente,
                            VariedadPan.valueOf(rs.getString("variedad_pan")),
                            FormatoPan.valueOf(rs.getString("formato_pan")));
                    case "REPOSTERIA" -> new PedidoReposteria(
                            idPedido, codigo, cantidad, prioridad, estado, cliente,
                            CategoriaReposteria.valueOf(rs.getString("categoria_reposteria")),
                            rs.getBoolean("requiere_cadena_frio"));
                    default -> throw new SQLException("Tipo de pedido desconocido en BD: " + tipo);
                };
                lista.add(pedido);
            }
        }
        return lista;
    }

    @Override
    public boolean actualizar(Pedido p) throws SQLException {
        String sql = "UPDATE pedidos SET\n" +
                     "    codigo = ?, cantidad = ?, prioridad = ?, estado = ?, tipo_pedido = ?,\n" +
                     "    tipo_harina = ?, peso_saco = ?, variedad_pan = ?, formato_pan = ?,\n" +
                     "    categoria_reposteria = ?, requiere_cadena_frio = ?, id_cliente = ?\n" +
                     "WHERE id_pedido = ?\n";

        try (Connection conn = ConnectionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            asignarParametros(ps, p);
            ps.setInt(13, p.getIdPedido());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean actualizarEstado(int idPedido, EstadoPedido nuevoEstado) throws SQLException {
        String sql = "UPDATE pedidos SET estado = ? WHERE id_pedido = ?";
        try (Connection conn = ConnectionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nuevoEstado.name());
            ps.setInt(2, idPedido);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean eliminar(int idPedido) throws SQLException {
        String sql = "DELETE FROM pedidos WHERE id_pedido = ?";
        try (Connection conn = ConnectionBD.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPedido);
            return ps.executeUpdate() > 0;
        }
    }

    private void asignarParametros(PreparedStatement ps, Pedido p) throws SQLException {
        ps.setString(1, p.getCodigo());
        ps.setInt(2, p.getCantidad());
        ps.setString(3, p.getPrioridad().name());
        ps.setString(4, p.getEstado().name());
        ps.setString(5, p.getTipoPedido());

        // Limpiar columnas de subtipos por defecto
        ps.setNull(6, Types.VARCHAR);
        ps.setNull(7, Types.INTEGER);
        ps.setNull(8, Types.VARCHAR);
        ps.setNull(9, Types.VARCHAR);
        ps.setNull(10, Types.VARCHAR);
        ps.setNull(11, Types.BOOLEAN);

        if (p instanceof PedidoHarina ph) {
            ps.setString(6, ph.getTipoHarina().name());
            ps.setInt(7, ph.getPesoSaco());
        } else if (p instanceof PedidoPan pp) {
            ps.setString(8, pp.getVariedad().name());
            ps.setString(9, pp.getFormato().name());
        } else if (p instanceof PedidoReposteria pr) {
            ps.setString(10, pr.getCategoria().name());
            ps.setBoolean(11, pr.isRequiereCadenaFrio());
        }

        ps.setInt(12, p.getCliente().getIdCliente());
    }
}