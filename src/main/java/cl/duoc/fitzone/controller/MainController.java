package cl.duoc.fitzone.controller;

import cl.duoc.fitzone.dao.MembresiaDAO;
import cl.duoc.fitzone.dao.MembresiaDAOImpl;
import cl.duoc.fitzone.dao.PersistenciaException;
import cl.duoc.fitzone.model.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import java.time.LocalDate;

public class MainController {

    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtApellido;
    @FXML private TextField txtCorreo;
    @FXML private TextField txtTelefono;

    @FXML private ComboBox<String> cmbTipo;
    @FXML private DatePicker dpInicio;
    @FXML private Spinner<Integer> spMeses;

    @FXML private VBox boxMusculacion;
    @FXML private CheckBox chkMaquinas;
    @FXML private CheckBox chkEvaluacion;

    @FXML private VBox boxGrupal;
    @FXML private TextField txtDisciplina;
    @FXML private Spinner<Integer> spClasesSemanales;

    @FXML private VBox boxPersonalizada;
    @FXML private TextField txtEntrenador;
    @FXML private Spinner<Integer> spSesionesMensuales;
    @FXML private CheckBox chkNutricion;

    @FXML private TextField txtBuscarRut;
    @FXML private TableView<Membresia> tblMembresias;
    @FXML private TableColumn<Membresia, String> colId;
    @FXML private TableColumn<Membresia, String> colRut;
    @FXML private TableColumn<Membresia, String> colSocio;
    @FXML private TableColumn<Membresia, String> colTipo;
    @FXML private TableColumn<Membresia, String> colDetalle;
    @FXML private TableColumn<Membresia, String> colInicio;
    @FXML private TableColumn<Membresia, String> colTermino;
    @FXML private TableColumn<Membresia, String> colTotal;
    @FXML private TableColumn<Membresia, String> colEstado;

    private final MembresiaDAO membresiaDAO = new MembresiaDAOImpl();
    private final ObservableList<Membresia> listaMembresias = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList("MUSCULACION", "GRUPAL", "PERSONALIZADA"));
        cmbTipo.setValue("MUSCULACION");
        actualizarPanelesTipo();

        cmbTipo.setOnAction(e -> actualizarPanelesTipo());

        dpInicio.setValue(LocalDate.now());
        spMeses.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 24, 1));
        spClasesSemanales.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 7, 3));
        spSesionesMensuales.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 30, 4));

        configurarTabla();
        cargarTabla();
    }

    private void actualizarPanelesTipo() {
        String tipo = cmbTipo.getValue();
        boolean esMusc = "MUSCULACION".equals(tipo);
        boolean esGrup = "GRUPAL".equals(tipo);
        boolean esPers = "PERSONALIZADA".equals(tipo);

        boxMusculacion.setVisible(esMusc);
        boxMusculacion.setManaged(esMusc);

        boxGrupal.setVisible(esGrup);
        boxGrupal.setManaged(esGrup);

        boxPersonalizada.setVisible(esPers);
        boxPersonalizada.setManaged(esPers);
    }

    private void configurarTabla() {
        colId.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getIdMembresia())));
        colRut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSocio().getRut()));
        colSocio.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSocio().getNombreCompleto()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipoNombre()));
        colDetalle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDetalleResumen()));
        colInicio.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFechaInicio().toString()));
        colTermino.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFechaTermino().toString()));
        colTotal.setCellValueFactory(c -> new SimpleStringProperty(String.format("$%,.0f", c.getValue().calcularTotal())));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));

        tblMembresias.setItems(listaMembresias);
    }

    @FXML
    private void onRegistrar() {
        try {
            if (txtRut.getText().isBlank() || txtNombre.getText().isBlank() || txtApellido.getText().isBlank()) {
                mostrarAlerta(Alert.AlertType.WARNING, "Campos requeridos", "Debes ingresar RUT, Nombre y Apellido del socio.");
                return;
            }

            Socio socio = new Socio(
                    txtRut.getText().trim(),
                    txtNombre.getText().trim(),
                    txtApellido.getText().trim(),
                    txtCorreo.getText().trim(),
                    txtTelefono.getText().trim()
            );

            LocalDate inicio = dpInicio.getValue() != null ? dpInicio.getValue() : LocalDate.now();
            LocalDate termino = inicio.plusMonths(spMeses.getValue());
            String tipo = cmbTipo.getValue();

            Membresia membresia = switch (tipo) {
                case "MUSCULACION" -> new MembresiaMusculacion(
                        0, socio, inicio, termino, "ACTIVA",
                        chkMaquinas.isSelected(),
                        chkEvaluacion.isSelected()
                );
                case "GRUPAL" -> {
                    if (txtDisciplina.getText().isBlank()) {
                        throw new IllegalArgumentException("Ingresa la disciplina grupal.");
                    }
                    yield new MembresiaGrupal(
                            0, socio, inicio, termino, "ACTIVA",
                            txtDisciplina.getText().trim(),
                            spClasesSemanales.getValue()
                    );
                }
                case "PERSONALIZADA" -> {
                    if (txtEntrenador.getText().isBlank()) {
                        throw new IllegalArgumentException("Ingresa el entrenador asignado.");
                    }
                    yield new MembresiaPersonalizada(
                            0, socio, inicio, termino, "ACTIVA",
                            txtEntrenador.getText().trim(),
                            spSesionesMensuales.getValue(),
                            chkNutricion.isSelected()
                    );
                }
                default -> throw new IllegalStateException("Tipo no válido: " + tipo);
            };

            membresiaDAO.registrarMembresia(membresia);
            limpiarFormulario();
            cargarTabla();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Registro exitoso", "Membresía registrada correctamente.");

        } catch (IllegalArgumentException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Validación", e.getMessage());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    @FXML
    private void onBuscarPorRut() {
        String rut = txtBuscarRut.getText().trim();
        if (rut.isEmpty()) {
            cargarTabla();
            return;
        }
        try {
            Membresia encontrada = membresiaDAO.buscarPorRut(rut);
            listaMembresias.clear();
            if (encontrada != null) {
                listaMembresias.add(encontrada);
            } else {
                mostrarAlerta(Alert.AlertType.INFORMATION, "Sin resultados", "No se encontró membresía para el RUT " + rut);
            }
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al buscar", e.getMessage());
        }
    }

    @FXML
    private void onRenovarSeleccionada() {
        Membresia seleccionada = tblMembresias.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Selecciona una membresía en la tabla para renovar.");
            return;
        }
        try {
            int meses = spMeses.getValue();
            seleccionada.renovar(meses);
            membresiaDAO.renovarMembresia(seleccionada);
            cargarTabla();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Renovada", "Membresía renovada por " + meses + " mes(es).");
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al renovar", e.getMessage());
        }
    }

    @FXML
    private void onEliminarSeleccionada() {
        Membresia seleccionada = tblMembresias.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Selecciona una membresía en la tabla para eliminar.");
            return;
        }
        try {
            membresiaDAO.eliminarMembresia(seleccionada.getIdMembresia());
            cargarTabla();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Eliminada", "Membresía eliminada correctamente.");
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar", e.getMessage());
        }
    }

    @FXML
    private void onRefrescar() {
        txtBuscarRut.clear();
        cargarTabla();
    }

    private void cargarTabla() {
        try {
            listaMembresias.setAll(membresiaDAO.listarTodas());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de conexión", e.getMessage());
        }
    }

    private void limpiarFormulario() {
        txtRut.clear();
        txtNombre.clear();
        txtApellido.clear();
        txtCorreo.clear();
        txtTelefono.clear();
        chkMaquinas.setSelected(true);
        chkEvaluacion.setSelected(false);
        txtDisciplina.clear();
        txtEntrenador.clear();
        chkNutricion.setSelected(false);
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}