package cl.estadiasur.estadiasur.controller;

import cl.estadiasur.estadiasur.exception.PersistenciaException;
import cl.estadiasur.estadiasur.exception.ReglaNegocioException;
import cl.estadiasur.estadiasur.model.Alojamiento;
import cl.estadiasur.estadiasur.repository.AlojamientoRepository;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.text.NumberFormat;
import java.util.Locale;
import java.util.Optional;

public class PrincipalController {

    @FXML private TextField txtBuscar;
    @FXML private TableView<Alojamiento> tablaAlojamientos;
    @FXML private TableColumn<Alojamiento, String> colCodigo;
    @FXML private TableColumn<Alojamiento, String> colTipo;
    @FXML private TableColumn<Alojamiento, String> colAnfitrion;
    @FXML private TableColumn<Alojamiento, String> colEstado;
    @FXML private TableColumn<Alojamiento, Number> colCosto;
    @FXML private Label lblMensaje;

    private final AlojamientoRepository repositorio = new AlojamientoRepository();
    private final ObservableList<Alojamiento> filas = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        configurarTabla();
        txtBuscar.textProperty().addListener((obs, anterior, actual) -> aplicarBusqueda());
        try {
            repositorio.recargar();
            aplicarBusqueda();
        } catch (PersistenciaException e) {
            mostrarMensaje("No se pudo cargar la información: " + e.getMessage());
        }
    }

    private void configurarTabla() {
        colCodigo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCodigo()));
        colTipo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTipo()));
        colAnfitrion.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getAnfitrion().toString()));
        colEstado.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEstado().toString()));
        colCosto.setCellValueFactory(d -> new SimpleIntegerProperty(d.getValue().calcularCostoTotal()));

        NumberFormat formatoPesos = NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL"));
        colCosto.setCellFactory(columna -> new TableCell<>() {
            @Override
            protected void updateItem(Number valor, boolean vacia) {
                super.updateItem(valor, vacia);
                setText(vacia || valor == null ? null : "$" + formatoPesos.format(valor.longValue()));
            }
        });

        tablaAlojamientos.setItems(filas);
    }

    // Búsqueda en tiempo real (RF3): se ejecuta con cada cambio del texto
    private void aplicarBusqueda() {
        filas.setAll(repositorio.buscar(txtBuscar.getText()));
    }

    // ---------- Acciones ----------
    @FXML
    private void onNuevo() {
        mostrarMensaje("El formulario se agrega en el siguiente paso.");
    }

    @FXML
    private void onEditar() {
        if (obtenerSeleccionado() == null) {
            return;
        }
        mostrarMensaje("El formulario se agrega en el siguiente paso.");
    }

    @FXML
    private void onAvanzarEstado() {
        Alojamiento seleccionado = obtenerSeleccionado();
        if (seleccionado == null) {
            return;
        }
        try {
            repositorio.avanzarEstado(seleccionado.getCodigo());
            aplicarBusqueda();
            mostrarMensaje("El alojamiento " + seleccionado.getCodigo() + " avanzó de estado.");
        } catch (ReglaNegocioException | PersistenciaException e) {
            mostrarMensaje(e.getMessage());
        }
    }

    @FXML
    private void onEliminar() {
        Alojamiento seleccionado = obtenerSeleccionado();
        if (seleccionado == null) {
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Desea eliminar el alojamiento " + seleccionado.getCodigo() + "?",
                ButtonType.OK, ButtonType.CANCEL);
        confirmacion.setHeaderText("Confirmar eliminación");
        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                repositorio.eliminar(seleccionado.getCodigo());
                aplicarBusqueda();
                mostrarMensaje("Alojamiento " + seleccionado.getCodigo() + " eliminado.");
            } catch (PersistenciaException e) {
                mostrarMensaje(e.getMessage());
            }
        }
    }

    // ---------- Auxiliares ----------
    private Alojamiento obtenerSeleccionado() {
        Alojamiento seleccionado = tablaAlojamientos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Seleccione un alojamiento de la tabla.");
        }
        return seleccionado;
    }

    private void mostrarMensaje(String mensaje) {
        lblMensaje.setText(mensaje);
    }
}