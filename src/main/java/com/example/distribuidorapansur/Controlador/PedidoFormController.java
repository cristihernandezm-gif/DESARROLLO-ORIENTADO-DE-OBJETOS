package com.example.distribuidorapansur.Controlador;

import com.example.distribuidorapansur.Excepcion.ReglaNegocioException;
import com.example.distribuidorapansur.Excepcion.ValidacionException;
import com.example.distribuidorapansur.Model.*;
import com.example.distribuidorapansur.Model.Enum.*;
import com.example.distribuidorapansur.Repositorio.ClienteRepository;
import com.example.distribuidorapansur.Repositorio.PedidoRepository;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.SQLException;

public class PedidoFormController {

    @FXML private TextField txtCodigo;
    @FXML private TextField txtCantidad;
    @FXML private ComboBox<PrioridadDespacho> cmbPrioridad;
    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private ComboBox<String> cmbTipoPedido;

    // Paneles dinámicos según subtipo (C1)
    @FXML private VBox boxHarina;
    @FXML private ComboBox<TipoHarina> cmbTipoHarina;
    @FXML private TextField txtPesoSaco;

    @FXML private VBox boxPan;
    @FXML private ComboBox<VariedadPan> cmbVariedadPan;
    @FXML private ComboBox<FormatoPan> cmbFormatoPan;

    @FXML private VBox boxReposteria;
    @FXML private ComboBox<CategoriaReposteria> cmbCategoriaReposteria;
    @FXML private CheckBox chkCadenaFrio;

    private PedidoRepository pedidoRepository;
    private Pedido pedidoEdicion;

    @FXML
    public void initialize() {
        cmbPrioridad.setItems(FXCollections.observableArrayList(PrioridadDespacho.values()));
        cmbTipoPedido.setItems(FXCollections.observableArrayList("HARINA", "PAN", "REPOSTERIA"));
        cmbTipoHarina.setItems(FXCollections.observableArrayList(TipoHarina.values()));
        cmbVariedadPan.setItems(FXCollections.observableArrayList(VariedadPan.values()));
        cmbFormatoPan.setItems(FXCollections.observableArrayList(FormatoPan.values()));
        cmbCategoriaReposteria.setItems(FXCollections.observableArrayList(CategoriaReposteria.values()));

        cmbTipoPedido.valueProperty().addListener((obs, oldVal, newVal) -> actualizarPanelTipo(newVal));
        actualizarPanelTipo(null);
    }

    public void inicializarDatos(PedidoRepository pedidoRepo, ClienteRepository clienteRepo, Pedido pedidoEdicion) {
        this.pedidoRepository = pedidoRepo;
        this.pedidoEdicion = pedidoEdicion;
        cmbCliente.setItems(clienteRepo.getClientesObservable());

        if (pedidoEdicion != null) {
            txtCodigo.setText(pedidoEdicion.getCodigo());
            txtCantidad.setText(String.valueOf(pedidoEdicion.getCantidad()));
            cmbPrioridad.setValue(pedidoEdicion.getPrioridad());
            cmbTipoPedido.setValue(pedidoEdicion.getTipoPedido());

            cmbCliente.getItems().stream()
                    .filter(c -> c.getIdCliente() == pedidoEdicion.getCliente().getIdCliente())
                    .findFirst()
                    .ifPresent(cmbCliente::setValue);

            if (pedidoEdicion instanceof PedidoHarina ph) {
                cmbTipoHarina.setValue(ph.getTipoHarina());
                txtPesoSaco.setText(String.valueOf(ph.getPesoSaco()));
            } else if (pedidoEdicion instanceof PedidoPan pp) {
                cmbVariedadPan.setValue(pp.getVariedad());
                cmbFormatoPan.setValue(pp.getFormato());
            } else if (pedidoEdicion instanceof PedidoReposteria pr) {
                cmbCategoriaReposteria.setValue(pr.getCategoria());
                chkCadenaFrio.setSelected(pr.isRequiereCadenaFrio());
            }
        }
    }

    private void actualizarPanelTipo(String tipo) {
        boolean esHarina = "HARINA".equals(tipo);
        boolean esPan = "PAN".equals(tipo);
        boolean esReposteria = "REPOSTERIA".equals(tipo);

        boxHarina.setVisible(esHarina); boxHarina.setManaged(esHarina);
        boxPan.setVisible(esPan); boxPan.setManaged(esPan);
        boxReposteria.setVisible(esReposteria); boxReposteria.setManaged(esReposteria);
    }

    @FXML
    private void onGuardar() {
        try {
            Pedido pedido = construirPedido();
            if (pedidoEdicion == null) {
                pedidoRepository.agregarPedido(pedido);
            } else {
                pedido.setIdPedido(pedidoEdicion.getIdPedido());
                pedido.setEstado(pedidoEdicion.getEstado());
                pedidoRepository.modificarPedido(pedido);
            }
            cerrar();
        } catch (ValidacionException | ReglaNegocioException e) {
            mostrarError("Validación", e.getMessage());
        } catch (SQLException e) {
            mostrarError("Error de Base de Datos", e.getMessage());
        }
    }

    private Pedido construirPedido() throws ValidacionException {
        String codigo = txtCodigo.getText() == null ? "" : txtCodigo.getText().trim().toUpperCase();
        PrioridadDespacho prioridad = cmbPrioridad.getValue();
        Cliente cliente = cmbCliente.getValue();
        String tipo = cmbTipoPedido.getValue();

        if (prioridad == null) throw new ValidacionException("Debe seleccionar la prioridad de despacho.");
        if (cliente == null) throw new ValidacionException("Debe seleccionar un cliente.");
        if (tipo == null) throw new ValidacionException("Debe seleccionar un tipo de pedido.");

        int cantidad;
        try {
            cantidad = Integer.parseInt(txtCantidad.getText().trim());
        } catch (NumberFormatException e) {
            throw new ValidacionException("La cantidad debe ser un número entero entre 1 y 100.");
        }

        EstadoPedido estadoInicial = (pedidoEdicion == null) ? EstadoPedido.REGISTRADO : pedidoEdicion.getEstado();

        return switch (tipo) {
            case "HARINA" -> {
                if (cmbTipoHarina.getValue() == null) throw new ValidacionException("Seleccione el tipo de harina.");
                int pesoSaco;
                try {
                    pesoSaco = Integer.parseInt(txtPesoSaco.getText().trim());
                } catch (NumberFormatException e) {
                    throw new ValidacionException("El peso del saco debe ser un número entero entre 10 y 50 kg.");
                }
                yield new PedidoHarina(0, codigo, cantidad, prioridad, estadoInicial, cliente, cmbTipoHarina.getValue(), pesoSaco);
            }
            case "PAN" -> {
                if (cmbVariedadPan.getValue() == null || cmbFormatoPan.getValue() == null) {
                    throw new ValidacionException("Seleccione variedad y formato del pan.");
                }
                yield new PedidoPan(0, codigo, cantidad, prioridad, estadoInicial, cliente, cmbVariedadPan.getValue(), cmbFormatoPan.getValue());
            }
            case "REPOSTERIA" -> {
                if (cmbCategoriaReposteria.getValue() == null) {
                    throw new ValidacionException("Seleccione la categoría de repostería.");
                }
                yield new PedidoReposteria(0, codigo, cantidad, prioridad, estadoInicial, cliente, cmbCategoriaReposteria.getValue(), chkCadenaFrio.isSelected());
            }
            default -> throw new ValidacionException("Tipo de pedido inválido.");
        };
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    private void cerrar() {
        ((Stage) txtCodigo.getScene().getWindow()).close();
    }

    private void mostrarError(String titulo, String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}