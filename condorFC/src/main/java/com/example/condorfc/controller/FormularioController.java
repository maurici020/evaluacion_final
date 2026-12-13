package com.example.condorfc.controller;

import com.example.condorfc.model.*;
import com.example.condorfc.repository.ClubRepository;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Optional;

public class FormularioController {
    @FXML private Label lblTituloFormulario;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombre;
    @FXML private TextField txtEdad;
    @FXML private TextField txtDorsal;
    @FXML private ComboBox<String> cbEstado;
    @FXML private DatePicker dpFechaIngreso;
    @FXML private ComboBox<DirectorTecnico> cbDirectorTecnico;
    @FXML private ComboBox<String> cbTipo;

    @FXML private TextField txtSueldoBase;
    @FXML private TextField txtGolesAsistencias;
    @FXML private ComboBox<String> cbCategoria;
    @FXML private TextField txtAsistencia;

    private ClubRepository repository;
    private MainController mainController;
    private Futbolista futbolistaEdicion;

    @FXML
    public void initialize() {
        cbEstado.getItems().addAll("En evaluación", "Disponible", "Lesionado", "Transferido");
        cbTipo.getItems().addAll("Profesional", "Juvenil");
        cbCategoria.getItems().addAll("Sub-17", "Sub-19", "Proyección");

        cbEstado.setValue("En evaluación");
        dpFechaIngreso.setValue(LocalDate.now());
        cbTipo.setValue("Profesional");
        handleCambioTipo();
    }

    public void inicializarDatos(ClubRepository repo, MainController mainCtrl, Futbolista editar) {
        this.repository = repo;
        this.mainController = mainCtrl;
        this.futbolistaEdicion = editar;
        cargarComboDT();

        if (editar != null) {
            lblTituloFormulario.setText("Editar Futbolista: " + editar.getCodigoFicha());
            txtCodigo.setText(editar.getCodigoFicha());
            txtCodigo.setDisable(true); // Condición C5 y RF4: identificador no editable
            txtNombre.setText(editar.getNombreCompleto());
            txtEdad.setText(String.valueOf(editar.getEdad()));
            txtDorsal.setText(String.valueOf(editar.getDorsal()));
            cbEstado.setValue(editar.getEstado());
            dpFechaIngreso.setValue(editar.getFechaIngreso());

            for (DirectorTecnico dt : cbDirectorTecnico.getItems()) {
                if (dt.getRut().equals(editar.getDirectorTecnico().getRut())) {
                    cbDirectorTecnico.setValue(dt);
                    break;
                }
            }

            if (editar instanceof JugadorProfesional) {
                cbTipo.setValue("Profesional");
                handleCambioTipo();
                JugadorProfesional jp = (JugadorProfesional) editar;
                txtSueldoBase.setText(String.valueOf(jp.getSueldoBase()));
                txtGolesAsistencias.setText(String.valueOf(jp.getGolesAsistencias()));
            } else if (editar instanceof JugadorJuvenil) {
                cbTipo.setValue("Juvenil");
                handleCambioTipo();
                JugadorJuvenil jj = (JugadorJuvenil) editar;
                cbCategoria.setValue(jj.getCategoriaFormativa());
                txtAsistencia.setText(String.valueOf(jj.getPorcentajeAsistencia()));
            }
            cbTipo.setDisable(true);
        }
    }

    private void cargarComboDT() {
        try {
            cbDirectorTecnico.getItems().setAll(repository.listarDirectoresTecnicos());
            if (!cbDirectorTecnico.getItems().isEmpty()) {
                cbDirectorTecnico.setValue(cbDirectorTecnico.getItems().get(0));
            }
        } catch (SQLException e) {
            mostrarError("Error BD", e.getMessage());
        }
    }

    // Requisito RF6: habilita solo los campos propios del tipo seleccionado
    @FXML
    private void handleCambioTipo() {
        boolean esProf = "Profesional".equals(cbTipo.getValue());
        txtSueldoBase.setDisable(!esProf);
        txtGolesAsistencias.setDisable(!esProf);

        cbCategoria.setDisable(esProf);
        txtAsistencia.setDisable(esProf);
    }

    // Permite registrar un DT desde el formulario (Requisito RF1)
    @FXML
    private void handleNuevoDT() {
        Dialog<DirectorTecnico> dialog = new Dialog<>();
        dialog.setTitle("Nuevo Director Técnico");
        dialog.setHeaderText("Registrar Director Técnico");

        ButtonType btnGuardar = new ButtonType("Guardar", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnGuardar, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);

        TextField rut = new TextField(); rut.setPromptText("12345678-9");
        TextField nombre = new TextField(); nombre.setPromptText("Nombre Completo");
        ComboBox<String> licencia = new ComboBox<>();
        licencia.getItems().addAll("Licencia PRO", "Licencia A", "Licencia B");
        licencia.setValue("Licencia PRO");
        TextField fono = new TextField(); fono.setPromptText("912345678");

        grid.addRow(0, new Label("RUT:"), rut);
        grid.addRow(1, new Label("Nombre:"), nombre);
        grid.addRow(2, new Label("Licencia:"), licencia);
        grid.addRow(3, new Label("Teléfono (9 dígitos):"), fono);
        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(btn -> {
            if (btn == btnGuardar) {
                return new DirectorTecnico(rut.getText().trim(), nombre.getText().trim(),
                        licencia.getValue(), fono.getText().trim());
            }
            return null;
        });

        Optional<DirectorTecnico> res = dialog.showAndWait();
        res.ifPresent(nuevoDT -> {
            try {
                if (nuevoDT.getRut().isEmpty() || nuevoDT.getNombreCompleto().isEmpty()
                        || !nuevoDT.getTelefono().matches("\\d{9}")) {
                    mostrarError("Validación DT", "Verifique RUT, nombre y que el teléfono tenga 9 dígitos.");
                    return;
                }
                repository.registrarDirectorTecnico(nuevoDT);
                cargarComboDT();
                cbDirectorTecnico.setValue(nuevoDT);
            } catch (SQLException e) {
                mostrarError("Error al registrar DT", e.getMessage());
            }
        });
    }

    @FXML
    private void handleGuardar() {
        try {
            Futbolista f = construirYValidarFutbolista();
            if (futbolistaEdicion == null) {
                repository.registrarFutbolista(f);
            } else {
                repository.actualizarFutbolista(f);
            }
            mainController.recargarDatos();
            cerrarVentana();
        } catch (NumberFormatException e) {
            mostrarError("Formato Numérico Inválido", "Revise que edad, dorsal y montos sean números enteros.");
        } catch (IllegalArgumentException e) {
            mostrarError("Error de Validación", e.getMessage());
        } catch (SQLException e) {
            mostrarError("Error en Base de Datos", e.getMessage());
        }
    }

    private Futbolista construirYValidarFutbolista() {
        String codigo = txtCodigo.getText().trim().toUpperCase();
        if (!codigo.matches("^JUG-\\d{4}$")) {
            throw new IllegalArgumentException("El código debe tener formato JUG- seguido de 4 dígitos (Ej: JUG-0010).");
        }

        String nombre = txtNombre.getText().trim();
        if (nombre.isEmpty()) {
            throw new IllegalArgumentException("El nombre completo es obligatorio.");
        }

        int edad = Integer.parseInt(txtEdad.getText().trim());
        if (edad < 15 || edad > 45) {
            throw new IllegalArgumentException("La edad debe estar entre 15 y 45 años.");
        }

        int dorsal = Integer.parseInt(txtDorsal.getText().trim());
        if (dorsal < 1 || dorsal > 99) {
            throw new IllegalArgumentException("El dorsal debe estar entre 1 y 99.");
        }

        String estado = cbEstado.getValue();
        LocalDate fecha = dpFechaIngreso.getValue();
        if (fecha == null) {
            throw new IllegalArgumentException("Debe seleccionar una fecha de ingreso.");
        }

        DirectorTecnico dt = cbDirectorTecnico.getValue();
        if (dt == null) {
            throw new IllegalArgumentException("Debe seleccionar un Director Técnico.");
        }

        if ("Profesional".equals(cbTipo.getValue())) {
            int sueldo = Integer.parseInt(txtSueldoBase.getText().trim());
            if (sueldo < 500000 || sueldo > 15000000) {
                throw new IllegalArgumentException("El sueldo base debe estar entre $500.000 y $15.000.000 CLP.");
            }
            int goles = Integer.parseInt(txtGolesAsistencias.getText().trim());
            if (goles < 0 || goles > 50) {
                throw new IllegalArgumentException("Los goles/asistencias deben estar entre 0 y 50.");
            }
            return new JugadorProfesional(codigo, nombre, edad, dorsal, estado, fecha, dt, sueldo, goles);
        } else {
            String cat = cbCategoria.getValue();
            if (cat == null) {
                throw new IllegalArgumentException("Seleccione una categoría formativa.");
            }
            int asist = Integer.parseInt(txtAsistencia.getText().trim());
            if (asist < 0 || asist > 100) {
                throw new IllegalArgumentException("El porcentaje de asistencia debe estar entre 0 y 100.");
            }
            return new JugadorJuvenil(codigo, nombre, edad, dorsal, estado, fecha, dt, cat, asist);
        }
    }

    @FXML
    private void handleCancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtCodigo.getScene().getWindow();
        stage.close();
    }

    private void mostrarError(String titulo, String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}