package com.example.distribuidorapansur.Repositorio;

import com.example.distribuidorapansur.DAO.PedidoDAO;
import com.example.distribuidorapansur.Excepcion.ReglaNegocioException;
import com.example.distribuidorapansur.Excepcion.ValidacionException;
import com.example.distribuidorapansur.Model.Pedido;
import com.example.distribuidorapansur.Model.PedidoHarina;
import com.example.distribuidorapansur.Model.Enum.EstadoPedido;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.SQLException;

public class PedidoRepository {
    private static final int MAX_PEDIDOS_POR_CLIENTE = 4; // R2
    private static final int MAX_PAN_NO_ENTREGADO = 10;   // R3
    private static final int MAX_HARINA_NO_ENTREGADA = 8; // R3
    private static final int MAX_REPOSTERIA_NO_ENTREGADA = 6; // R3

    private final PedidoDAO pedidoDAO;
    private final ObservableList<Pedido> pedidosObservable;

    public PedidoRepository(PedidoDAO pedidoDAO) {
        this.pedidoDAO = pedidoDAO;
        this.pedidosObservable = FXCollections.observableArrayList();
    }

    public ObservableList<Pedido> getPedidosObservable() {
        return pedidosObservable;
    }

    public void refrescar() throws SQLException {
        pedidosObservable.setAll(pedidoDAO.listarTodos());
    }

    public boolean agregarPedido(Pedido pedido) throws ValidacionException, ReglaNegocioException, SQLException {
        validarDatosPedido(pedido);
        validarReglasNegocio(pedido, false);

        boolean ok = pedidoDAO.insertar(pedido);
        if (ok) {
            refrescar();
        }
        return ok;
    }

    public boolean modificarPedido(Pedido pedido) throws ValidacionException, ReglaNegocioException, SQLException {
        validarDatosPedido(pedido);
        validarReglasNegocio(pedido, true);

        boolean ok = pedidoDAO.actualizar(pedido);
        if (ok) {
            refrescar();
        }
        return ok;
    }

    // C6: Avanza estrictamente al siguiente estado (Registrado -> En preparación -> En reparto -> Entregado)
    public boolean avanzarEstado(Pedido pedido) throws ReglaNegocioException, SQLException {
        EstadoPedido siguiente = pedido.getEstado().siguiente();
        if (siguiente == null) {
            throw new ReglaNegocioException("El pedido " + pedido.getCodigo() + " ya se encuentra en estado Entregado.");
        }
        boolean ok = pedidoDAO.actualizarEstado(pedido.getIdPedido(), siguiente);
        if (ok) {
            refrescar();
        }
        return ok;
    }

    public boolean eliminarPedido(Pedido pedido) throws SQLException {
        boolean ok = pedidoDAO.eliminar(pedido.getIdPedido());
        if (ok) {
            pedidosObservable.remove(pedido);
        }
        return ok;
    }

    private void validarDatosPedido(Pedido p) throws ValidacionException {
        if (p.getCodigo() == null || !p.getCodigo().matches("^PED-\\d{4}$")) {
            throw new ValidacionException("El código debe tener formato PED-XXXX (ejemplo: PED-0105).");
        }
        if (p.getCantidad() < 1 || p.getCantidad() > 100) {
            throw new ValidacionException("La cantidad base debe estar entre 1 y 100.");
        }
        if (p.getCliente() == null) {
            throw new ValidacionException("Debe asociar un cliente al pedido.");
        }
        if (p instanceof PedidoHarina ph) {
            if (ph.getPesoSaco() < 10 || ph.getPesoSaco() > 50) {
                throw new ValidacionException("El peso del saco de harina debe estar entre 10 y 50 kg.");
            }
        }
    }

    private void validarReglasNegocio(Pedido pedido, boolean esEdicion) throws ReglaNegocioException {
        // C5: Evitar códigos duplicados
        boolean codigoDuplicado = pedidosObservable.stream()
                .anyMatch(p -> p.getCodigo().equalsIgnoreCase(pedido.getCodigo())
                        && (!esEdicion || p.getIdPedido() != pedido.getIdPedido()));
        if (codigoDuplicado) {
            throw new ReglaNegocioException("Ya existe un pedido con el código " + pedido.getCodigo() + ".");
        }

        // R2: Máximo 4 pedidos por cliente
        long pedidosCliente = pedidosObservable.stream()
                .filter(p -> p.getCliente().getIdCliente() == pedido.getCliente().getIdCliente())
                .filter(p -> !esEdicion || p.getIdPedido() != pedido.getIdPedido())
                .count();
        if (pedidosCliente >= MAX_PEDIDOS_POR_CLIENTE) {
            throw new ReglaNegocioException("El cliente " + pedido.getCliente().getNombreComercial()
                    + " ya alcanzó el límite máximo de " + MAX_PEDIDOS_POR_CLIENTE + " pedidos (R2).");
        }

        // R3: Capacidad máxima por tipo en pedidos NO entregados
        if (pedido.getEstado() != EstadoPedido.ENTREGADO) {
            int limiteTipo = switch (pedido.getTipoPedido()) {
                case "PAN" -> MAX_PAN_NO_ENTREGADO;
                case "HARINA" -> MAX_HARINA_NO_ENTREGADA;
                case "REPOSTERIA" -> MAX_REPOSTERIA_NO_ENTREGADA;
                default -> 0;
            };

            long activosDelTipo = pedidosObservable.stream()
                    .filter(p -> p.getEstado() != EstadoPedido.ENTREGADO)
                    .filter(p -> p.getTipoPedido().equals(pedido.getTipoPedido()))
                    .filter(p -> !esEdicion || p.getIdPedido() != pedido.getIdPedido())
                    .count();

            if (activosDelTipo >= limiteTipo) {
                throw new ReglaNegocioException("Se alcanzó el límite de " + limiteTipo
                        + " pedidos no entregados para el tipo " + pedido.getTipoPedido() + " (R3).");
            }
        }
    }
}