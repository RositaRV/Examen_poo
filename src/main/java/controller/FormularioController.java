package controller;

import dao.PersistenciaException;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import model.EstadoReserva;
import model.FocoLED;
import model.Organizador;
import model.Proyector;
import model.ReservaIluminacion;
import model.ValidacionException;
import repository.ReservaRepository;

public class FormularioController {
    @FXML private Label lblTitulo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtDescripcion;
    @FXML private TextField txtJornadas;
    @FXML private Label lblEstadoReserva;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private VBox seccionFoco;
    @FXML private TextField txtPotencia;
    @FXML private ComboBox<String> cmbMontaje;
    @FXML private VBox seccionProyector;
    @FXML private ComboBox<String> cmbResolucion;
    @FXML private ComboBox<String> cmbSoporte;
    @FXML private ComboBox<Organizador> cmbOrganizador;
    @FXML private CheckBox chkNuevoOrganizador;
    @FXML private GridPane gridNuevoOrganizador;
    @FXML private TextField txtCodigoOrganizador;
    @FXML private TextField txtNombreOrganizador;
    @FXML private TextField txtCorreoOrganizador;

    private ReservaRepository repositorio;
    private ReservaIluminacion reservaOriginal;
    private boolean guardado = false;
    private String codigoGuardado;
    private String mensajeResultado;

    @FXML
    public void initialize() {
        cmbTipo.getItems().addAll(FocoLED.TIPO, Proyector.TIPO);
        cmbMontaje.getItems().addAll(FocoLED.MONTAJE_BASICO, FocoLED.MONTAJE_REFORZADO);
        cmbResolucion.getItems().addAll(Proyector.RESOLUCION_HD, Proyector.RESOLUCION_FULL_HD);
        cmbSoporte.getItems().addAll(Proyector.SOPORTE_MESA, Proyector.SOPORTE_TRIPODE);

        cmbTipo.valueProperty().addListener((obs, anterior, nuevo) -> actualizarCamposPorTipo());
        chkNuevoOrganizador.selectedProperty().addListener((obs, anterior, nuevo) -> actualizarCamposOrganizador());

        actualizarCamposPorTipo();
        actualizarCamposOrganizador();
    }

    public void inicializar(ReservaRepository repositorio, ReservaIluminacion reserva) {
        this.repositorio = repositorio;
        this.reservaOriginal = reserva;
        cmbOrganizador.getItems().setAll(repositorio.obtenerOrganizadores());

        if (reserva == null) {
            lblTitulo.setText("Nueva reserva de iluminación");
            lblEstadoReserva.setText(EstadoReserva.PENDIENTE + " (toda reserva nueva inicia así)");
            return;
        }

        lblTitulo.setText("Editar reserva " + reserva.getCodigo());
        txtCodigo.setText(reserva.getCodigo());
        txtCodigo.setDisable(true);
        txtDescripcion.setText(reserva.getDescripcion());
        txtJornadas.setText(String.valueOf(reserva.getCantidadJornadas()));
        lblEstadoReserva.setText(reserva.getEstado() + " (solo cambia con Avanzar estado)");
        cmbTipo.setValue(reserva.getTipo());
        if (reserva instanceof FocoLED) {
            FocoLED foco = (FocoLED) reserva;
            txtPotencia.setText(String.valueOf(foco.getPotenciaWatts()));
            cmbMontaje.setValue(foco.getMontaje());
        } else if (reserva instanceof Proyector) {
            Proyector proyector = (Proyector) reserva;
            cmbResolucion.setValue(proyector.getResolucion());
            cmbSoporte.setValue(proyector.getSoporte());
        }
        cmbOrganizador.getSelectionModel().select(reserva.getOrganizador());
    }

    @FXML
    private void onGuardar() {
        try {
            Organizador organizador = obtenerOrganizador();
            ReservaIluminacion reserva = construirReserva(organizador);

            if (chkNuevoOrganizador.isSelected()) {
                repositorio.registrarOrganizador(organizador);
                cmbOrganizador.getItems().setAll(repositorio.obtenerOrganizadores());
                cmbOrganizador.getSelectionModel().select(organizador);
                chkNuevoOrganizador.setSelected(false);
            }

            if (reservaOriginal == null) {
                repositorio.registrar(reserva);
                mensajeResultado = "Reserva " + reserva.getCodigo() + " registrada: " + reserva.getValorFormateado() + ".";
            } else {
                repositorio.actualizar(reserva);
                mensajeResultado = "Reserva " + reserva.getCodigo() + " actualizada: " + reserva.getValorFormateado() + ".";
            }
            guardado = true;
            codigoGuardado = reserva.getCodigo();
            cerrarVentana();
        } catch (ValidacionException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Datos no válidos", e.getMessage());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        guardado = false;
        cerrarVentana();
    }

    public boolean isGuardado() {
        return guardado;
    }

    public String getCodigoGuardado() {
        return codigoGuardado;
    }

    public String getMensajeResultado() {
        return mensajeResultado;
    }

    private Organizador obtenerOrganizador() {
        if (chkNuevoOrganizador.isSelected()) {
            return new Organizador(txtCodigoOrganizador.getText(), txtNombreOrganizador.getText(),
                    txtCorreoOrganizador.getText());
        }
        Organizador seleccionado = cmbOrganizador.getValue();
        if (seleccionado == null) {
            throw new ValidacionException("Seleccione un organizador.");
        }
        return seleccionado;
    }

    private ReservaIluminacion construirReserva(Organizador organizador) {
        String codigo = txtCodigo.getText();
        if (reservaOriginal != null) {
            codigo = reservaOriginal.getCodigo();
        }
        String descripcion = txtDescripcion.getText();
        int jornadas = leerEntero(txtJornadas, "cantidad de jornadas");
        String tipo = cmbTipo.getValue();
        if (tipo == null) {
            throw new ValidacionException("Seleccione el tipo de reserva.");
        }

        if (FocoLED.TIPO.equals(tipo)) {
            int potencia = leerEntero(txtPotencia, "potencia en watts");
            String montaje = cmbMontaje.getValue();
            if (reservaOriginal == null) {
                return new FocoLED(codigo, descripcion, jornadas, organizador, potencia, montaje);
            }
            return new FocoLED(codigo, descripcion, jornadas, reservaOriginal.getEstado(), organizador, potencia, montaje);
        }

        String resolucion = cmbResolucion.getValue();
        String soporte = cmbSoporte.getValue();
        if (reservaOriginal == null) {
            return new Proyector(codigo, descripcion, jornadas, organizador, resolucion, soporte);
        }
        return new Proyector(codigo, descripcion, jornadas, reservaOriginal.getEstado(), organizador, resolucion, soporte);
    }

    private int leerEntero(TextField campo, String nombreCampo) {
        String texto = "";
        if (campo.getText() != null) {
            texto = campo.getText().trim();
        }
        if (texto.isEmpty()) {
            throw new ValidacionException("La " + nombreCampo + " es obligatoria.");
        }
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            throw new ValidacionException("La " + nombreCampo + " debe ser un número.");
        }
    }

    private void actualizarCamposPorTipo() {
        String tipo = cmbTipo.getValue();
        seccionFoco.setDisable(!FocoLED.TIPO.equals(tipo));
        seccionProyector.setDisable(!Proyector.TIPO.equals(tipo));
    }

    private void actualizarCamposOrganizador() {
        boolean nuevo = chkNuevoOrganizador.isSelected();
        cmbOrganizador.setDisable(nuevo);
        gridNuevoOrganizador.setDisable(!nuevo);
    }

    private void cerrarVentana() {
        Stage ventana = (Stage) txtDescripcion.getScene().getWindow();
        ventana.close();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo, mensaje, ButtonType.OK);
        alerta.setTitle(titulo);
        alerta.setHeaderText(titulo);
        alerta.getDialogPane().getStylesheets()
                .add(getClass().getResource("/view/estilos.css").toExternalForm());
        alerta.initOwner(txtDescripcion.getScene().getWindow());
        alerta.showAndWait();
    }
}