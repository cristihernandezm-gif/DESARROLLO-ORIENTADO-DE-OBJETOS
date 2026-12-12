package com.example.distribuidorapansur.Repositorio;
import com.example.distribuidorapansur.DAO.ClienteDAO;
import com.example.distribuidorapansur.Excepcion.ReglaNegocioException;
import com.example.distribuidorapansur.Excepcion.ValidacionException;
import com.example.distribuidorapansur.Model.Cliente;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.SQLException;

public class ClienteRepository {
    private final ClienteDAO clienteDAO;
    private final ObservableList<Cliente> clientesObservable;

    public ClienteRepository(ClienteDAO clienteDAO) {
        this.clienteDAO = clienteDAO;
        this.clientesObservable = FXCollections.observableArrayList();
    }

    public ObservableList<Cliente> getClientesObservable() {
        return clientesObservable;
    }

    public void refrescar() throws SQLException {
        clientesObservable.setAll(clienteDAO.listarTodos());
    }

    public boolean registrarCliente(Cliente cliente) throws ValidacionException, ReglaNegocioException, SQLException {
        if (cliente.getRut() == null || cliente.getRut().isBlank()) {
            throw new ValidacionException("El RUT del cliente es obligatorio.");
        }
        if (cliente.getNombreComercial() == null || cliente.getNombreComercial().isBlank()) {
            throw new ValidacionException("El nombre comercial es obligatorio.");
        }
        if (cliente.getTipoLocal() == null) {
            throw new ValidacionException("Debe seleccionar el tipo de local.");
        }
        if (cliente.getTelefono() == null || !cliente.getTelefono().matches("^\\d{9}$")) {
            throw new ValidacionException("El teléfono debe contener exactamente 9 dígitos numéricos.");
        }

        boolean rutExiste = clientesObservable.stream()
                .anyMatch(c -> c.getRut().equalsIgnoreCase(cliente.getRut()));
        if (rutExiste) {
            throw new ReglaNegocioException("Ya existe un cliente registrado con el RUT " + cliente.getRut() + ".");
        }

        boolean ok = clienteDAO.insertar(cliente);
        if (ok) {
            refrescar();
        }
        return ok;
    }
}