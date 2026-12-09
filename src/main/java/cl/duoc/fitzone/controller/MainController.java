package cl.duoc.fitzone.controller;

import cl.duoc.fitzone.dao.MembresiaDAO;
import cl.duoc.fitzone.dao.MembresiaDAOImpl;
import cl.duoc.fitzone.exception.PersistenciaException;
import cl.duoc.fitzone.exception.ValidacionException;
import cl.duoc.fitzone.model.Membresia;
import cl.duoc.fitzone.model.PlanGrupal;
import cl.duoc.fitzone.model.PlanMusculacion;
import cl.duoc.fitzone.model.Socio;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.ArrayList;

public class MainController {

    // Campos del formulario
    @FXML private TextField txtCodigo;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtApellido;
    @FXML private TextField txtTelefono;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private ComboBox<String> cmbEstado;
    @FXML private Spinner<Integer> spMeses;
    @FXML private TextField txtPrecioBase;

    // Campos específicos de Musculación
    @FXML private CheckBox chkAcceso247;
    @FXML private CheckBox chkEvaluacion;

    // Campos específicos de Grupal
    @FXML private TextField txtDisciplina;
    @FXML private Spinner<Integer> spClasesSemanales;

    // Filtro y Tabla
    @FXML private TextField txtBuscar;
    @FXML private TableView<Membresia> tblMembresias;
    @FXML private TableColumn<Membresia, String> colCodigo;
    @FXML private TableColumn<Membresia, String> colSocio;
    @FXML private TableColumn<Membresia, String> colRut;
    @FXML private TableColumn<Membresia, String> colTipo;
    @FXML private TableColumn<Membresia, String> colDetalle;
    @FXML private TableColumn<Membresia, String> colEstado;
    @FXML private TableColumn<Membresia, String> colTotal;

    private final MembresiaDAO membresiaDAO = new MembresiaDAOImpl() {
        @Override
        public void registrarMembresia(Membresia membresia) {

        }
    };
    private final ObservableList<Membresia> listaTabla = FXCollections.observableArrayList();
    private ArrayList<Membresia> listaCompleta = new ArrayList<>();

    @FXML
    public void initialize() {
        // Opciones de ComboBox y Spinners
        cmbTipo.setItems(FXCollections.observableArrayList("MUSCULACION", "GRUPAL"));
        cmbTipo.setValue("MUSCULACION");

        cmbEstado.setItems(FXCollections.observableArrayList("PENDIENTE", "ACTIVA", "FINALIZADA"));
        cmbEstado.setValue("PENDIENTE");

        spMeses.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 24, 1));
        spClasesSemanales.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 7, 3));

        // Configurar columnas de la tabla
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colSocio.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSocio().getNombreCompleto()));
        colRut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSocio().getRut()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipoNombre()));
        colDetalle.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDetalleResumen()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colTotal.setCellValueFactory(c -> new SimpleStringProperty(String.format("$%,.0f", c.getValue().calcularTotal())));

        tblMembresias.setItems(listaTabla);

        // Al seleccionar una fila, carga sus datos arriba para poder editarla
        tblMembresias.getSelectionModel().selectedItemProperty().addListener((obs, vieja, seleccionada) -> {
            if (seleccionada != null) {
                cargarEnFormulario(seleccionada);
            }
        });

        onTipoCambiado();
        cargarTabla();
    }

    @FXML
    private void onTipoCambiado() {
        boolean esMusculacion = "MUSCULACION".equals(cmbTipo.getValue());
        chkAcceso247.setDisable(!esMusculacion);
        chkEvaluacion.setDisable(!esMusculacion);
        txtDisciplina.setDisable(esMusculacion);
        spClasesSemanales.setDisable(esMusculacion);
    }

    @FXML
    private void onRegistrar() {
        try {
            validarCampos();
            String codigo = txtCodigo.getText().trim().toUpperCase();

            if (membresiaDAO.existeCodigo(codigo)) {
                throw new ValidacionException("El código " + codigo + " ya existe en el sistema.");
            }

            // Toda membresía nueva nace en PENDIENTE
            Membresia nueva = construirMembresiaDesdeFormulario(0, 0, "PENDIENTE");
            membresiaDAO.registrar(nueva);

            limpiarFormulario();
            cargarTabla();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Registrada", "Membresía creada en estado PENDIENTE.");

        } catch (ValidacionException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Datos inválidos", e.getMessage());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    @FXML
    private void onActualizar() {
        Membresia seleccionada = tblMembresias.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Atención", "Selecciona una membresía de la tabla para actualizar.");
            return;
        }
        try {
            validarCampos();
            Membresia editada = construirMembresiaDesdeFormulario(
                    seleccionada.getIdMembresia(),
                    seleccionada.getSocio().getIdSocio(),
                    cmbEstado.getValue()
            );
            membresiaDAO.actualizar(editada);

            limpiarFormulario();
            cargarTabla();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Actualizada", "Cambios guardados correctamente.");

        } catch (ValidacionException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Datos inválidos", e.getMessage());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        Membresia seleccionada = tblMembresias.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Atención", "Selecciona una membresía de la tabla para eliminar.");
            return;
        }
        try {
            membresiaDAO.eliminar(seleccionada.getIdMembresia());
            limpiarFormulario();
            cargarTabla();
            mostrarAlerta(Alert.AlertType.INFORMATION, "Eliminada", "Membresía eliminada del sistema.");
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar", e.getMessage());
        }
    }

    @FXML
    private void onBuscar() {
        String filtro = txtBuscar.getText().trim().toLowerCase();
        if (filtro.isEmpty()) {
            listaTabla.setAll(listaCompleta);
            return;
        }
        ArrayList<Membresia> filtradas = new ArrayList<>();
        for (Membresia m : listaCompleta) {
            if (m.getCodigo().toLowerCase().contains(filtro) ||
                    m.getSocio().getRut().toLowerCase().contains(filtro) ||
                    m.getEstado().toLowerCase().contains(filtro)) {
                filtradas.add(m);
            }
        }
        listaTabla.setAll(filtradas);
    }

    @FXML
    private void onLimpiar() {
        limpiarFormulario();
        txtBuscar.clear();
        cargarTabla();
    }

    private void cargarTabla() {
        try {
            listaCompleta = membresiaDAO.listarTodas();
            listaTabla.setAll(listaCompleta);
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de conexión", e.getMessage());
        }
    }

    private void validarCampos() throws ValidacionException {
        if (txtCodigo.getText().isBlank() || txtRut.getText().isBlank() ||
                txtNombre.getText().isBlank() || txtApellido.getText().isBlank() ||
                txtPrecioBase.getText().isBlank()) {
            throw new ValidacionException("Completa Código, RUT, Nombre, Apellido y Precio Base.");
        }
        try {
            double precio = Double.parseDouble(txtPrecioBase.getText().trim());
            if (precio <= 0) {
                throw new ValidacionException("El precio base debe ser mayor a 0.");
            }
        } catch (NumberFormatException e) {
            throw new ValidacionException("El precio base debe ser un número válido.");
        }
        if ("GRUPAL".equals(cmbTipo.getValue()) && txtDisciplina.getText().isBlank()) {
            throw new ValidacionException("Debes indicar la disciplina para un plan grupal.");
        }
    }

    private Membresia construirMembresiaDesdeFormulario(int idMembresia, int idSocio, String estado) {
        Socio socio = new Socio(
                idSocio,
                txtRut.getText().trim(),
                txtNombre.getText().trim(),
                txtApellido.getText().trim(),
                txtTelefono.getText().trim()
        );

        String codigo = txtCodigo.getText().trim().toUpperCase();
        int meses = spMeses.getValue();
        double precio = Double.parseDouble(txtPrecioBase.getText().trim());

        if ("MUSCULACION".equals(cmbTipo.getValue())) {
            return new PlanMusculacion(
                    idMembresia, codigo, socio, estado, meses, precio,
                    chkAcceso247.isSelected(),
                    chkEvaluacion.isSelected()
            );
        } else {
            return new PlanGrupal(
                    idMembresia, codigo, socio, estado, meses, precio,
                    txtDisciplina.getText().trim(),
                    spClasesSemanales.getValue()
            );
        }
    }

    private void cargarEnFormulario(Membresia m) {
        txtCodigo.setText(m.getCodigo());
        txtCodigo.setDisable(true); // El código único no se edita
        txtRut.setText(m.getSocio().getRut());
        txtNombre.setText(m.getSocio().getNombre());
        txtApellido.setText(m.getSocio().getApellido());
        txtTelefono.setText(m.getSocio().getTelefono());
        cmbTipo.setValue(m.getTipoNombre());
        cmbTipo.setDisable(true);
        cmbEstado.setValue(m.getEstado());
        spMeses.getValueFactory().setValue(m.getMeses());
        txtPrecioBase.setText(String.valueOf((int) m.getPrecioBase()));

        if (m instanceof PlanMusculacion) {
            PlanMusculacion pm = (PlanMusculacion) m;
            chkAcceso247.setSelected(pm.isAcceso247());
            chkEvaluacion.setSelected(pm.isEvaluacionFisica());
        } else if (m instanceof PlanGrupal) {
            PlanGrupal pg = (PlanGrupal) m;
            txtDisciplina.setText(pg.getDisciplina());
            spClasesSemanales.getValueFactory().setValue(pg.getClasesSemanales());
        }
        onTipoCambiado();
    }

    private void limpiarFormulario() {
        tblMembresias.getSelectionModel().clearSelection();
        txtCodigo.clear();
        txtCodigo.setDisable(false);
        txtRut.clear();
        txtNombre.clear();
        txtApellido.clear();
        txtTelefono.clear();
        cmbTipo.setValue("MUSCULACION");
        cmbTipo.setDisable(false);
        cmbEstado.setValue("PENDIENTE");
        spMeses.getValueFactory().setValue(1);
        txtPrecioBase.clear();
        chkAcceso247.setSelected(false);
        chkEvaluacion.setSelected(false);
        txtDisciplina.clear();
        spClasesSemanales.getValueFactory().setValue(3);
        onTipoCambiado();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}