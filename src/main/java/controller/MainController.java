package controller;

import dao.PersistenciaException;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import javafx.beans.property.SimpleIntegerProperty;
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
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.EstadoReserva;
import model.ReservaIluminacion;
import model.ValidacionException;
import repository.ReservaRepository;

public class MainController {
    private static final List<String> CLASES_ESTADO =
            List.of("estado-pendiente", "estado-en-proceso", "estado-finalizada");

    @FXML private TextField txtBuscar;
    @FXML private TableView<ReservaIluminacion> tabla;
    @FXML private TableColumn<ReservaIluminacion, String> colCodigo;
    @FXML private TableColumn<ReservaIluminacion, String> colTipo;
    @FXML private TableColumn<ReservaIluminacion, String> colDescripcion;
    @FXML private TableColumn<ReservaIluminacion, String> colOrganizador;
    @FXML private TableColumn<ReservaIluminacion, Number> colJornadas;
    @FXML private TableColumn<ReservaIluminacion, String> colEstado;
    @FXML private TableColumn<ReservaIluminacion, String> colValor;
    @FXML private Button btnEditar;
    @FXML private Button btnAvanzar;
    @FXML private Button btnEliminar;
    @FXML private Label lblEstado;

    private final ObservableList<ReservaIluminacion> datos = FXCollections.observableArrayList();
    private FilteredList<ReservaIluminacion> filtrados;
    private ReservaRepository repositorio;

    @FXML
    public void initialize() {
        colCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigo()));
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipo()));
        colDescripcion.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDescripcion()));
        colOrganizador.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getOrganizador().toString()));
        colJornadas.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().getCantidadJornadas()));
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstado().getEtiqueta()));
        colValor.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getValorFormateado()));

        filtrados = new FilteredList<>(datos, reserva -> true);
        SortedList<ReservaIluminacion> ordenados = new SortedList<>(filtrados);
        ordenados.comparatorProperty().bind(tabla.comparatorProperty());
        tabla.setItems(ordenados);

        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> aplicarFiltro(nuevo));

        tabla.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(ReservaIluminacion reserva, boolean vacia) {
                super.updateItem(reserva, vacia);
                getStyleClass().removeAll(CLASES_ESTADO);
                if (!vacia && reserva != null) {
                    getStyleClass().add(claseCss(reserva.getEstado()));
                }
            }
        });

        tabla.getSelectionModel().selectedItemProperty()
                .addListener((obs, anterior, seleccionada) -> actualizarBotones(seleccionada));
        actualizarBotones(null);
    }

    public void setRepositorio(ReservaRepository repositorio) {
        this.repositorio = repositorio;
        recargarDesdeBaseDatos();
    }

    @FXML
    private void onNuevo() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        ReservaIluminacion seleccionada = obtenerSeleccion("editar");
        if (seleccionada == null) {
            return;
        }
        if (!repositorio.puedeModificarse(seleccionada)) {
            mostrarAlerta(Alert.AlertType.WARNING, "Edición bloqueada",
                    "La reserva " + seleccionada.getCodigo() + " está finalizada, no se puede editar.");
            return;
        }
        abrirFormulario(seleccionada);
    }

    @FXML
    private void onAvanzarEstado() {
        ReservaIluminacion seleccionada = obtenerSeleccion("avanzar de estado");
        if (seleccionada == null) {
            return;
        }
        if (seleccionada.estaFinalizada()) {
            mostrarAlerta(Alert.AlertType.WARNING, "Estado final",
                    "La reserva " + seleccionada.getCodigo() + " ya está finalizada.");
            return;
        }
        EstadoReserva actual = seleccionada.getEstado();
        EstadoReserva siguiente = actual.siguiente();
        String aviso = "";
        if (siguiente.esFinal()) {
            aviso = "\n\nAtención: una reserva Finalizada ya no podrá editarse ni eliminarse.";
        }
        if (!confirmar("Avanzar estado", "¿Avanzar la reserva " + seleccionada.getCodigo() + " de "
                + actual + " a " + siguiente + "?\nEl estado no se puede retroceder." + aviso)) {
            return;
        }
        try {
            EstadoReserva nuevo = repositorio.avanzarEstado(seleccionada.getCodigo());
            refrescarTabla();
            seleccionarPorCodigo(seleccionada.getCodigo());
            mostrarEstado("Reserva " + seleccionada.getCodigo() + " ahora está en estado " + nuevo + ".");
        } catch (ValidacionException | PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "No se pudo avanzar el estado", e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        ReservaIluminacion seleccionada = obtenerSeleccion("eliminar");
        if (seleccionada == null) {
            return;
        }
        if (!repositorio.puedeModificarse(seleccionada)) {
            mostrarAlerta(Alert.AlertType.WARNING, "Eliminación bloqueada",
                    "La reserva " + seleccionada.getCodigo() + " está finalizada, no se puede eliminar.");
            return;
        }
        if (!confirmar("Confirmar eliminación", "¿Eliminar definitivamente la reserva "
                + seleccionada.getCodigo() + " (" + seleccionada.getDescripcion() + ")?")) {
            return;
        }
        try {
            repositorio.eliminar(seleccionada.getCodigo());
            refrescarTabla();
            mostrarEstado("Reserva " + seleccionada.getCodigo() + " eliminada.");
        } catch (ValidacionException | PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "No se pudo eliminar", e.getMessage());
        }
    }

    @FXML
    private void onRecargar() {
        recargarDesdeBaseDatos();
    }

    @FXML
    private void onLimpiarBusqueda() {
        txtBuscar.clear();
    }

    private void abrirFormulario(ReservaIluminacion reserva) {
        if (repositorio == null) {
            mostrarAlerta(Alert.AlertType.ERROR, "Sin datos", "La aplicación no tiene acceso al Repository.");
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/formulario-view.fxml"));
            Parent raiz = loader.load();
            FormularioController controlador = loader.getController();
            controlador.inicializar(repositorio, reserva);

            Stage ventana = new Stage();
            if (reserva == null) {
                ventana.setTitle("LuzEscena | Nueva reserva");
            } else {
                ventana.setTitle("LuzEscena | Editar " + reserva.getCodigo());
            }
            ventana.initModality(Modality.APPLICATION_MODAL);
            ventana.initOwner(tabla.getScene().getWindow());
            ventana.setScene(new Scene(raiz));
            ventana.setResizable(false);
            ventana.showAndWait();

            if (controlador.isGuardado()) {
                refrescarTabla();
                seleccionarPorCodigo(controlador.getCodigoGuardado());
                mostrarEstado(controlador.getMensajeResultado());
            }
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "No se pudo abrir el formulario", e.getMessage());
        }
    }

    private void recargarDesdeBaseDatos() {
        try {
            repositorio.cargarDesdeBaseDatos();
            refrescarTabla();
            mostrarEstado("Datos cargados desde MySQL: " + datos.size() + " reserva(s).");
        } catch (PersistenciaException e) {
            datos.clear();
            mostrarEstado("Sin conexión con MySQL.");
            mostrarAlerta(Alert.AlertType.ERROR, "Error de conexión", e.getMessage());
        }
    }

    private void refrescarTabla() {
        datos.setAll(repositorio.obtenerReservas());
        aplicarFiltro(txtBuscar.getText());
        tabla.refresh();
        actualizarBotones(tabla.getSelectionModel().getSelectedItem());
    }

    private void aplicarFiltro(String texto) {
        if (repositorio == null || texto == null || texto.trim().isEmpty()) {
            filtrados.setPredicate(reserva -> true);
            return;
        }
        List<ReservaIluminacion> coincidencias = repositorio.buscar(texto);
        filtrados.setPredicate(reserva -> coincidencias.contains(reserva));
    }

    private ReservaIluminacion obtenerSeleccion(String accion) {
        ReservaIluminacion seleccionada = tabla.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta(Alert.AlertType.INFORMATION, "Sin selección",
                    "Seleccione una reserva de la tabla para " + accion + ".");
        }
        return seleccionada;
    }

    private void seleccionarPorCodigo(String codigo) {
        for (ReservaIluminacion reserva : tabla.getItems()) {
            if (reserva.getCodigo().equals(codigo)) {
                tabla.getSelectionModel().select(reserva);
                tabla.scrollTo(reserva);
                return;
            }
        }
    }

    private void actualizarBotones(ReservaIluminacion seleccionada) {
        boolean bloqueada = seleccionada != null && seleccionada.estaFinalizada();
        btnEditar.setDisable(bloqueada);
        btnAvanzar.setDisable(bloqueada);
        btnEliminar.setDisable(bloqueada);
    }

    private String claseCss(EstadoReserva estado) {
        if (estado == EstadoReserva.PENDIENTE) {
            return "estado-pendiente";
        } else if (estado == EstadoReserva.EN_PROCESO) {
            return "estado-en-proceso";
        } else {
            return "estado-finalizada";
        }
    }

    private void mostrarEstado(String mensaje) {
        lblEstado.setText(mensaje);
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo, mensaje, ButtonType.OK);
        alerta.setTitle(titulo);
        alerta.setHeaderText(titulo);
        aplicarEstilos(alerta);
        alerta.showAndWait();
    }

    private boolean confirmar(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, mensaje, ButtonType.YES, ButtonType.NO);
        alerta.setTitle(titulo);
        alerta.setHeaderText(titulo);
        aplicarEstilos(alerta);
        Optional<ButtonType> respuesta = alerta.showAndWait();
        return respuesta.isPresent() && respuesta.get() == ButtonType.YES;
    }

    private void aplicarEstilos(Alert alerta) {
        alerta.getDialogPane().getStylesheets()
                .add(getClass().getResource("/view/estilos.css").toExternalForm());
        if (tabla.getScene() != null && tabla.getScene().getWindow() != null) {
            alerta.initOwner(tabla.getScene().getWindow());
        }
    }
}