package cl.duoc.aulalab.controller;

import cl.duoc.aulalab.App;
import cl.duoc.aulalab.dao.InstitucionMySQLDAO;
import cl.duoc.aulalab.dao.PersistenciaException;
import cl.duoc.aulalab.dao.ReservaMySQLDAO;
import cl.duoc.aulalab.model.ReservaTaller;
import cl.duoc.aulalab.model.TallerQuimica;
import cl.duoc.aulalab.model.TallerRobotica;
import cl.duoc.aulalab.repository.TallerRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Optional;

/**
 * Controlador de la ventana principal: búsqueda, tabla y área de mensajes.
 * Accede a los datos únicamente a través de TallerRepository.
 */
public class MainController {

    // El repositorio recibe los DAO por sus interfaces (InstitucionDAO y ReservaDAO).
    private final TallerRepository repository =
            new TallerRepository(new InstitucionMySQLDAO(), new ReservaMySQLDAO());

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cbFiltroTipo;

    @FXML private TableView<ReservaTaller> tabla;
    @FXML private TableColumn<ReservaTaller, String> colCodigo;
    @FXML private TableColumn<ReservaTaller, String> colTipo;
    @FXML private TableColumn<ReservaTaller, String> colInstitucion;
    @FXML private TableColumn<ReservaTaller, String> colEstado;
    @FXML private TableColumn<ReservaTaller, String> colValor;

    @FXML private Label lblMensaje;

    private final ObservableList<ReservaTaller> reservas = FXCollections.observableArrayList();
    private FilteredList<ReservaTaller> reservasFiltradas;

    @FXML
    private void initialize() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colInstitucion.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getInstitucion().getNombre()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colValor.setCellValueFactory(c ->
                new SimpleStringProperty(ReservaTaller.formatearValor(c.getValue().calcularValor())));
        tabla.setPlaceholder(new Label("No hay solicitudes para mostrar."));

        // Tabla -> lista ordenable -> lista filtrada -> lista observable con los datos.
        reservasFiltradas = new FilteredList<>(reservas, r -> true);
        SortedList<ReservaTaller> ordenadas = new SortedList<>(reservasFiltradas);
        ordenadas.comparatorProperty().bind(tabla.comparatorProperty());
        tabla.setItems(ordenadas);

        // Variante I3: selector de tipo combinado con la búsqueda en tiempo real (RF3).
        cbFiltroTipo.setItems(FXCollections.observableArrayList(
                ReservaTaller.TODOS, TallerQuimica.TIPO, TallerRobotica.TIPO));
        cbFiltroTipo.setValue(ReservaTaller.TODOS);
        txtBuscar.textProperty().addListener((obs, anterior, actual) -> aplicarFiltro());
        cbFiltroTipo.valueProperty().addListener((obs, anterior, actual) -> aplicarFiltro());

        cargarTabla();
    }

    // ---------------------------------------------------------------- acciones

    @FXML
    private void onNuevo() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        ReservaTaller seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una solicitud de la tabla para editar.");
            return;
        }
        abrirFormulario(seleccionada);
    }

    @FXML
    private void onEliminar() {
        ReservaTaller seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarError("Selecciona una solicitud de la tabla para eliminar.");
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar la solicitud " + seleccionada.getCodigo() + "? Esta acción no se puede deshacer.",
                ButtonType.OK, ButtonType.CANCEL);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText(null);
        confirmacion.getDialogPane().getStylesheets().add(App.hojaEstilos());
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isEmpty() || respuesta.get() != ButtonType.OK) {
            mostrarInfo("Eliminación cancelada.");
            return;
        }
        try {
            repository.eliminar(seleccionada.getCodigo());
            cargarTabla();
            mostrarExito("Solicitud " + seleccionada.getCodigo() + " eliminada correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    // ---------------------------------------------------------------- apoyo

    /** Abre el formulario secundario: vacío para registrar o precargado para editar. */
    private void abrirFormulario(ReservaTaller aEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("view/registro-view.fxml"));
            Parent raiz = loader.load();
            RegistroController controlador = loader.getController();
            controlador.inicializar(repository, aEditar);

            Scene escena = new Scene(raiz);
            escena.getStylesheets().add(App.hojaEstilos());
            Stage ventana = new Stage();
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.initOwner(tabla.getScene().getWindow());
            ventana.setTitle(aEditar == null ? "Registrar solicitud" : "Editar solicitud");
            ventana.setScene(escena);
            ventana.showAndWait();

            if (controlador.isGuardado()) {
                cargarTabla();
                mostrarExito(aEditar == null
                        ? "Solicitud registrada correctamente."
                        : "Solicitud " + aEditar.getCodigo() + " actualizada correctamente.");
            } else if (aEditar != null) {
                mostrarInfo("Edición cancelada.");
            }
        } catch (IOException e) {
            mostrarError("No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    /** Vuelve a leer todas las solicitudes desde la base de datos y las muestra en la tabla. */
    private void cargarTabla() {
        try {
            reservas.setAll(repository.obtenerTodas());
        } catch (PersistenciaException e) {
            reservas.clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    private void aplicarFiltro() {
        String texto = txtBuscar.getText();
        String tipo = cbFiltroTipo.getValue();
        reservasFiltradas.setPredicate(r -> r.coincideConBusqueda(texto, tipo));
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#e8f5f1", "#8cc9b8", "#12503f");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "#eef3f8", "#a8c1d9", "#1f3a56");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(mensaje);
    }
}
