package com.example.distribuidorapansur;

import com.example.distribuidorapansur.Controlador.MainController;
import com.example.distribuidorapansur.DAO.ClienteDAOimp;
import com.example.distribuidorapansur.DAO.ClienteDAO;
import com.example.distribuidorapansur.DAO.PedidoDAO;
import com.example.distribuidorapansur.DAO.PedidoDAOimp;
import com.example.distribuidorapansur.Repositorio.ClienteRepository;
import com.example.distribuidorapansur.Repositorio.PedidoRepository;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class mainApp extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        // Inyección de dependencias desde el punto de entrada (desacopla Controlador del DAO)
        ClienteDAO clienteDAO = new ClienteDAOimp();
        PedidoDAO pedidoDAO = new PedidoDAOimp();
        ClienteRepository clienteRepo = new ClienteRepository(clienteDAO);
        PedidoRepository pedidoRepo = new PedidoRepository(pedidoDAO);

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/distribuidorapansur/main-View.fxml"));
        Scene scene = new Scene(loader.load(), 1050, 600);

        MainController mainController = loader.getController();
        mainController.inicializarRepositorios(pedidoRepo, clienteRepo);

        stage.setTitle("Distribuidora PanSur - Gestión de Pedidos y Despachos");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }}