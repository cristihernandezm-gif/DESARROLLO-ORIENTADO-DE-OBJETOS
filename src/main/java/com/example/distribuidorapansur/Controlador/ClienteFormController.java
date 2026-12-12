package com.example.distribuidorapansur.Controlador;

import com.example.distribuidorapansur.Excepcion.ReglaNegocioException;
import com.example.distribuidorapansur.Excepcion.ValidacionException;
import com.example.distribuidorapansur.Model.Cliente;
import com.example.distribuidorapansur.Model.Enum.TipoLocal;
import com.example.distribuidorapansur.Repositorio.ClienteRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.sql.SQLException;

public class ClienteFormController {

        @FXML private TextField txtRut;
        @FXML private TextField txtNombreComercial;
        @FXML private ComboBox<TipoLocal> cmbTipoLocal;
        @FXML private TextField txtTelefono;

        private ClienteRepository clienteRepository;

        @FXML
        public void initialize() {
            cmbTipoLocal.setItems(FXCollections.observableArrayList(TipoLocal.values()));
        }

        public void setClienteRepository(ClienteRepository clienteRepository) {
            this.clienteRepository = clienteRepository;
        }

        @FXML
        private void onGuardar() {
            try {
                Cliente nuevo = new Cliente(
                        0,
                        txtRut.getText().trim(),
                        txtNombreComercial.getText().trim(),
                        cmbTipoLocal.getValue(),
                        txtTelefono.getText().trim()
                );
                clienteRepository.registrarCliente(nuevo);
                cerrar();
            } catch (ValidacionException | ReglaNegocioException e) {
                mostrarError("Validación de Cliente", e.getMessage());
            } catch (SQLException e) {
                mostrarError("Error de Base de Datos", e.getMessage());
            }
        }

        @FXML
        private void onCancelar() {
            cerrar();
        }

        private void cerrar() {
            ((Stage) txtRut.getScene().getWindow()).close();
        }

        private void mostrarError(String titulo, String msg) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle(titulo);
            alert.setHeaderText(null);
            alert.setContentText(msg);
            alert.showAndWait();
        }

}
