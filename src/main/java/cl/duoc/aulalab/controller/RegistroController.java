package cl.duoc.aulalab.controller;

import cl.duoc.aulalab.dao.PersistenciaException;
import cl.duoc.aulalab.exception.ReglaNegocioException;
import cl.duoc.aulalab.model.Institucion;
import cl.duoc.aulalab.model.ReservaTaller;
import cl.duoc.aulalab.model.TallerQuimica;
import cl.duoc.aulalab.model.TallerRobotica;
import cl.duoc.aulalab.repository.TallerRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 * Controlador del formulario secundario: registra una solicitud nueva o edita una existente.
 * Recibe el repositorio y la solicitud a editar desde MainController mediante inicializar().
 */
public class RegistroController {

    private TallerRepository repository;

    /** Solicitud que se está editando; null cuando el formulario registra una nueva. */
    private ReservaTaller reservaEnEdicion;
    private boolean guardado;

    @FXML private Label lblTitulo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtSesiones;
    @FXML private ComboBox<String> cbTipo;
    @FXML private ComboBox<String> cbEstado;

    @FXML private ComboBox<Institucion> cbInstitucion;
    @FXML private CheckBox chkNuevaInstitucion;
    @FXML private TextField txtEntCodigo;
    @FXML private TextField txtEntNombre;
    @FXML private TextField txtEntCorreo;

    @FXML private TextField txtParticipantes;
    @FXML private ComboBox<String> cbNivel;
    @FXML private ComboBox<String> cbKit;
    @FXML private ComboBox<String> cbModalidad;

    @FXML private Button btnGuardar;
    @FXML private Button btnCancelar;
    @FXML private Label lblMensaje;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(TallerQuimica.TIPO, TallerRobotica.TIPO));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());

        cbEstado.setItems(FXCollections.observableArrayList(ReservaTaller.ESTADOS));
        cbEstado.setValue(ReservaTaller.ESTADO_PENDIENTE);
        cbEstado.setDisable(true); // una solicitud nueva siempre inicia en Pendiente

        cbNivel.setItems(FXCollections.observableArrayList(TallerQuimica.NIVELES));
        cbKit.setItems(FXCollections.observableArrayList(TallerRobotica.KITS));
        cbModalidad.setItems(FXCollections.observableArrayList(TallerRobotica.MODALIDADES));

        chkNuevaInstitucion.selectedProperty().addListener((obs, anterior, actual) -> actualizarCamposInstitucion());

        actualizarCamposPorTipo();
        actualizarCamposInstitucion();
    }

    /**
     * Recibe los datos desde la ventana principal.
     *
     * @param repository repositorio con el que se guardan los datos.
     * @param aEditar    solicitud a editar, o null para registrar una nueva.
     */
    public void inicializar(TallerRepository repository, ReservaTaller aEditar) {
        this.repository = repository;
        cargarInstituciones();
        if (aEditar != null) {
            precargar(aEditar);
        }
    }

    /** @return true si la solicitud se guardó en la base de datos. */
    public boolean isGuardado() {
        return guardado;
    }

    // ---------------------------------------------------------------- acciones

    @FXML
    private void onGuardar() {
        try {
            ReservaTaller reserva = crearReservaDesdeFormulario();
            boolean institucionNueva = chkNuevaInstitucion.isSelected();
            if (reservaEnEdicion == null) {
                repository.registrar(reserva, institucionNueva);
            } else {
                repository.actualizar(reserva, institucionNueva);
            }
            guardado = true;
            cerrar();
        } catch (IllegalArgumentException | ReglaNegocioException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    // ---------------------------------------------------------------- apoyo

    private void cargarInstituciones() {
        try {
            cbInstitucion.setItems(FXCollections.observableArrayList(repository.obtenerInstituciones()));
        } catch (PersistenciaException e) {
            mostrarError("Error al leer las instituciones: " + e.getMessage());
        }
    }

    /** Llena el formulario con los datos de la solicitud y bloquea el código y el tipo. */
    private void precargar(ReservaTaller reserva) {
        reservaEnEdicion = reserva;
        lblTitulo.setText("Editar solicitud");
        btnGuardar.setText("Guardar cambios");

        txtCodigo.setText(reserva.getCodigo());
        txtCodigo.setDisable(true);
        txtDescripcion.setText(reserva.getDescripcion());
        txtSesiones.setText(String.valueOf(reserva.getSesiones()));
        cbTipo.setValue(reserva.getTipo());
        cbTipo.setDisable(true);
        cbEstado.setDisable(false);
        cbEstado.setValue(reserva.getEstado());

        for (Institucion institucion : cbInstitucion.getItems()) {
            if (institucion.equals(reserva.getInstitucion())) {
                cbInstitucion.setValue(institucion);
            }
        }

        if (reserva instanceof TallerQuimica quimica) {
            txtParticipantes.setText(String.valueOf(quimica.getParticipantes()));
            cbNivel.setValue(quimica.getNivel());
        } else if (reserva instanceof TallerRobotica robotica) {
            cbKit.setValue(robotica.getKit());
            cbModalidad.setValue(robotica.getModalidad());
        }
    }

    /** Construye la solicitud según el tipo elegido; ignora los campos deshabilitados. */
    private ReservaTaller crearReservaDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo de taller.");
        }
        String codigo = reservaEnEdicion == null ? txtCodigo.getText() : reservaEnEdicion.getCodigo();
        String descripcion = txtDescripcion.getText();
        int sesiones = leerEntero(txtSesiones.getText(), "La cantidad de sesiones debe ser un número entero.");
        Institucion institucion = obtenerInstitucion();

        ReservaTaller reserva;
        if (TallerQuimica.TIPO.equals(tipo)) {
            int participantes = leerEntero(txtParticipantes.getText(),
                    "Los participantes deben ser un número entero.");
            reserva = new TallerQuimica(codigo, descripcion, sesiones, institucion,
                    participantes, cbNivel.getValue());
        } else {
            reserva = new TallerRobotica(codigo, descripcion, sesiones, institucion,
                    cbKit.getValue(), cbModalidad.getValue());
        }
        if (reservaEnEdicion != null) {
            reserva.setEstado(cbEstado.getValue());
        }
        return reserva;
    }

    /** @return la institución nueva escrita en el formulario o la existente seleccionada. */
    private Institucion obtenerInstitucion() {
        if (chkNuevaInstitucion.isSelected()) {
            return new Institucion(txtEntCodigo.getText(), txtEntNombre.getText(), txtEntCorreo.getText());
        }
        Institucion seleccionada = cbInstitucion.getValue();
        if (seleccionada == null) {
            throw new IllegalArgumentException("Selecciona una institución o registra una nueva.");
        }
        return seleccionada;
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    /** RF6: habilita únicamente los campos propios del tipo elegido. */
    private void actualizarCamposPorTipo() {
        boolean esQuimica = TallerQuimica.TIPO.equals(cbTipo.getValue());
        boolean esRobotica = TallerRobotica.TIPO.equals(cbTipo.getValue());
        txtParticipantes.setDisable(!esQuimica);
        cbNivel.setDisable(!esQuimica);
        cbKit.setDisable(!esRobotica);
        cbModalidad.setDisable(!esRobotica);
    }

    private void actualizarCamposInstitucion() {
        boolean nueva = chkNuevaInstitucion.isSelected();
        cbInstitucion.setDisable(nueva);
        txtEntCodigo.setDisable(!nueva);
        txtEntNombre.setDisable(!nueva);
        txtEntCorreo.setDisable(!nueva);
    }

    private void cerrar() {
        ((Stage) btnGuardar.getScene().getWindow()).close();
    }

    private void mostrarError(String mensaje) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: #fbeeee;"
                + " -fx-border-color: #e0a3a3; -fx-text-fill: #8a1f1f;");
        lblMensaje.setText(mensaje);
    }
}
