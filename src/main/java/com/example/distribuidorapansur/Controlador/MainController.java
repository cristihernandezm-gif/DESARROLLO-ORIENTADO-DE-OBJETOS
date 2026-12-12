package com.example.distribuidorapansur.Controlador;

import com.example.distribuidorapansur.Excepcion.ReglaNegocioException;
import com.example.distribuidorapansur.Model.Pedido;
import com.example.distribuidorapansur.Repositorio.ClienteRepository;
import com.example.distribuidorapansur.Repositorio.PedidoRepository;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;

import javafx.collections.transformation.FilteredList;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;

import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

public class MainController {

    @FXML private TextField txtBuscar;
    @FXML private TableView<Pedido> tablaPedidos;
    @FXML private TableColumn<Pedido, String> colCodigo;
    @FXML private TableColumn<Pedido, String> colCliente;
    @FXML private TableColumn<Pedido, String> colTipo;
    @FXML private TableColumn<Pedido, String> colDetalle;
    @FXML private TableColumn<Pedido, Integer> colCantidad;
    @FXML private TableColumn<Pedido, String> colPrioridad;
    @FXML private TableColumn<Pedido, String> colEstado;
    @FXML private TableColumn<Pedido, Double> colCostoTotal;

    private PedidoRepository pedidoRepository;
    private ClienteRepository clienteRepository;
    private FilteredList<Pedido> pedidosFiltrados;

    @FXML
    public void initialize() {
        configurarColumnas();
    }

    public void inicializarRepositorios(PedidoRepository pedidoRepository, ClienteRepository clienteRepository) {
        this.pedidoRepository = pedidoRepository;
        this.clienteRepository = clienteRepository;

        try {
            clienteRepository.refrescar();
            pedidoRepository.refrescar();
            pedidosFiltrados = new FilteredList<>(pedidoRepository.getPedidosObservable(), p -> true);
            tablaPedidos.setItems(pedidosFiltrados);
            configurarFiltroDinamico();
        } catch (SQLException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Conexión", "No se pudieron cargar los datos: " + e.getMessage());
        }
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colCliente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCliente().getNombreComercial()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipoPedido()));
        colDetalle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDetalleEspecifico()));
        colCantidad.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getCantidad()).asObject());
        colPrioridad.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPrioridad().toString()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado().toString()));
        // Polimorfismo visible en la tabla (IE 1.5.1, C2)
        colCostoTotal.setCellValueFactory(c -> new SimpleDoubleProperty(c.getValue().calcularCostoEnvio(0)).asObject());
    }

    private void configurarFiltroDinamico() {
        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> {
            pedidosFiltrados.setPredicate(pedido -> {
                if (nuevo == null || nuevo.isBlank()) {
                    return true;
                }
                String filtro = nuevo.toLowerCase();
                return pedido.getCodigo().toLowerCase().contains(filtro)
                        || pedido.getCliente().getNombreComercial().toLowerCase().contains(filtro)
                        || pedido.getTipoPedido().toLowerCase().contains(filtro)
                        || pedido.getEstado().toString().toLowerCase().contains(filtro);
            });
        });
    }

    @FXML
    private void onNuevoPedido() {
        abrirFormularioPedido(null);
    }

    @FXML
    private void onEditarPedido() {
        Pedido seleccionado = tablaPedidos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Aviso", "Seleccione un pedido para editar.");
            return;
        }
        abrirFormularioPedido(seleccionado);
    }

    @FXML
    private void onAvanzarEstado() {
        Pedido seleccionado = tablaPedidos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Aviso", "Seleccione un pedido para avanzar su estado.");
            return;
        }
        try {
            pedidoRepository.avanzarEstado(seleccionado);
        } catch (ReglaNegocioException | SQLException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "No se pudo cambiar estado", e.getMessage());
        }
    }

    @FXML
    private void onVerGuiaDespacho() {
        Pedido seleccionado = tablaPedidos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Aviso", "Seleccione un pedido para generar la guía.");
            return;
        }
        // Polimorfismo de interfaz Despachable (C3)
        mostrarAlerta(Alert.AlertType.INFORMATION, "Guía de Despacho", seleccionado.getDetalleEspecifico());
    }

    @FXML
    private void onEliminarPedido() {
        Pedido seleccionado = tablaPedidos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Aviso", "Seleccione un pedido para eliminar.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "¿Eliminar el pedido " + seleccionado.getCodigo() + "?", ButtonType.YES, ButtonType.NO);
        Optional<ButtonType> res = confirm.showAndWait();
        if (res.isPresent() && res.get() == ButtonType.YES) {
            try {
                pedidoRepository.eliminarPedido(seleccionado);
            } catch (SQLException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar", e.getMessage());
            }
        }
    }

    @FXML
    private void onNuevoCliente() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/distribuidorapansur/ClienteForm-View.fxml"));
            Parent root = loader.load();
            ClienteFormController controller = loader.getController();
            controller.setClienteRepository(clienteRepository);

            Stage stage = new Stage();
            stage.setTitle("Registrar Cliente - PanSur");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));
            stage.showAndWait();
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Vista", "No se pudo abrir el formulario de cliente: " + e.getMessage());
        }
    }

    private void abrirFormularioPedido(Pedido pedidoAEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/distribuidorapansur/PedidoForm-View.fxml"));
            Parent root = loader.load();
            PedidoFormController controller = loader.getController();
            controller.inicializarDatos(pedidoRepository, clienteRepository, pedidoAEditar);

            Stage stage = new Stage();
            stage.setTitle(pedidoAEditar == null ? "Nuevo Pedido - PanSur" : "Editar Pedido - PanSur");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));
            stage.showAndWait();
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Vista", "No se pudo abrir el formulario de pedido: " + e.getMessage());
        }
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}