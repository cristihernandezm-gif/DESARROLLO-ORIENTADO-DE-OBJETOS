package com.example.distribuidorapansur.Model;

import com.example.distribuidorapansur.DAO.PedidoDAO;
import javafx.fxml.FXML;
import javafx.scene.control.*;

public class PedidoController {

    @FXML private TextField txtCodigo;
    @FXML
    private TextField txtCantidad;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private ComboBox<String> cmbPrioridad;
    @FXML private Label lblResultado;

    private PedidoDAO dao = new PedidoDAO();

    @FXML
    public void initialize(){
        cmbTipo.getItems().addAll("Harina", "Pan", "Reposteria");
        cmbPrioridad.getItems().addAll("normal", "urgente");
    }
    @FXML
    public void onGuardar(){
        try {
            String codigo = txtCodigo.getText();
            int cantidad = Integer.parseInt(txtCantidad.getText());
            String prioridad = cmbPrioridad.getValue();
            String tipo =  cmbTipo.getValue();

            Cliente cliente = new Cliente("12345678-9", "Almacen Don Pepe");
            Pedido p = null;

            if (tipo.equals("Harina")) {
                p = new Harina(codigo, cantidad, prioridad, cliente, "fuerza", 25);
            }
            if (tipo.equals("Pan")) {
                p = new Pan(codigo, cantidad, prioridad, cliente, "marraqueta", "fresco");
            }
            if (tipo.equals("Reposteria")) {
                p = new Reposteria(codigo, cantidad, prioridad, cliente, "tortas", true);
            }

            dao.guardar(p);
            lblResultado.setText("Pedido guardado" + p.generarGuia());

        } catch (Exception e) {
            lblResultado.setText("Erorr" + e.getMessage());
        }
    }
}
