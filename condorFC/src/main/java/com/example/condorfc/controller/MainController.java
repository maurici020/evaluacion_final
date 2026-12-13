package com.example.condorfc.controller;

import com.example.condorfc.model.Futbolista;
import com.example.condorfc.repository.ClubRepository;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

public class MainController {
    @FXML private TableView<Futbolista> tablaFutbolistas;
    @FXML private TableColumn<Futbolista, String> colCodigo;
    @FXML private TableColumn<Futbolista, String> colNombre;
    @FXML private TableColumn<Futbolista, String> colTipo;
    @FXML private TableColumn<Futbolista, Integer> colDorsal;
    @FXML private TableColumn<Futbolista, String> colDT;
    @FXML private TableColumn<Futbolista, String> colEstado;
    @FXML private TableColumn<Futbolista, String> colRemuneracion;

    @FXML private TextField txtBuscar;
    @FXML private Label lblTotalRegistrados;   // Requisito I4
    @FXML private Label lblSumaRemuneraciones; // Requisito I4

    private final ClubRepository repository = new ClubRepository();
    private final ObservableList<Futbolista> listaMaster = FXCollections.observableArrayList();
    private FilteredList<Futbolista> listaFiltrada;

    @FXML
    public void initialize() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigoFicha()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombreCompleto()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipoContrato()));
        colDorsal.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getDorsal()).asObject());
        colDT.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDirectorTecnico().getNombreCompleto()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colRemuneracion.setCellValueFactory(c -> {
            Futbolista f = c.getValue();
            String texto = String.format("$%,d", f.calcularRemuneracionMensual());
            if (f.isAplicaDescuentoR4()) texto += " (-10% R4)";
            return new SimpleStringProperty(texto);
        });

        listaFiltrada = new FilteredList<>(listaMaster, p -> true);
        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> {
            listaFiltrada.setPredicate(f -> {
                if (newVal == null || newVal.trim().isEmpty()) return true;
                String filtro = newVal.toLowerCase();
                return f.getCodigoFicha().toLowerCase().contains(filtro)
                        || f.getDirectorTecnico().getNombreCompleto().toLowerCase().contains(filtro)
                        || f.getDirectorTecnico().getRut().toLowerCase().contains(filtro);
            });
        });

        tablaFutbolistas.setItems(listaFiltrada);
        recargarDatos();
    }

    public void recargarDatos() {
        try {
            listaMaster.setAll(repository.listarFutbolistasConR4());
            actualizarIndicadoresI4();
        } catch (SQLException e) {
            mostrarError("Error al cargar datos", e.getMessage());
        }
    }

    // Requisito I4: actualización permanente de cantidad y suma total
    private void actualizarIndicadoresI4() {
        int total = listaMaster.size();
        long suma = listaMaster.stream().mapToLong(Futbolista::calcularRemuneracionMensual).sum();
        lblTotalRegistrados.setText("Futbolistas Registrados: " + total);
        lblSumaRemuneraciones.setText(String.format("Planilla Mensual Total: $%,d CLP", suma));
    }

    @FXML
    private void handleNuevo() {
        abrirFormulario(null);
    }

    @FXML
    private void handleEditar() {
        Futbolista seleccionado = tablaFutbolistas.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta("Atención", "Seleccione un futbolista de la tabla para editar.");
            return;
        }
        abrirFormulario(seleccionado);
    }

    @FXML
    private void handleEliminar() {
        Futbolista seleccionado = tablaFutbolistas.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta("Atención", "Seleccione un futbolista de la tabla para eliminar.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar Eliminación");
        confirm.setHeaderText("¿Eliminar ficha " + seleccionado.getCodigoFicha() + "?");
        confirm.setContentText("Se eliminará a " + seleccionado.getNombreCompleto() + " y se recalculará R4.");

        Optional<ButtonType> res = confirm.showAndWait();
        if (res.isPresent() && res.get() == ButtonType.OK) {
            try {
                repository.eliminarFutbolista(seleccionado.getCodigoFicha());
                recargarDatos();
            } catch (SQLException e) {
                mostrarError("Error al eliminar", e.getMessage());
            }
        }
    }

    private void abrirFormulario(Futbolista futbolistaEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/condorfc/formulario-view.fxml"));
            Stage stage = new Stage();
            stage.setScene(new Scene(loader.load()));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle(futbolistaEditar == null ? "Registrar Futbolista" : "Editar Futbolista");

            FormularioController ctrl = loader.getController();
            ctrl.inicializarDatos(repository, this, futbolistaEditar);

            stage.showAndWait();
        } catch (IOException e) {
            mostrarError("Error de Interfaz", e.getMessage());
        }
    }

    private void mostrarAlerta(String titulo, String msg) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    private void mostrarError(String titulo, String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}