package com.example.distribuidorapansur.DAO;

import com.example.distribuidorapansur.Model.Pedido;
import com.example.distribuidorapansur.Model.Enum.EstadoPedido;
import java.sql.SQLException;
import java.util.List;

public interface PedidoDAO {
    boolean insertar(Pedido pedido) throws SQLException;
    List<Pedido> listarTodos() throws SQLException;
    boolean actualizar(Pedido pedido) throws SQLException;
    boolean actualizarEstado(int idPedido, EstadoPedido nuevoEstado) throws SQLException;
    boolean eliminar(int idPedido) throws SQLException;
}