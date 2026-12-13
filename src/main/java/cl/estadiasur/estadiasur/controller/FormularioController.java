package cl.estadiasur.estadiasur.controller;

import cl.estadiasur.estadiasur.exception.PersistenciaException;
import cl.estadiasur.estadiasur.exception.ReglaNegocioException;
import cl.estadiasur.estadiasur.exception.ValidacionException;
import cl.estadiasur.estadiasur.model.Alojamiento;
import cl.estadiasur.estadiasur.model.Anfitrion;
import cl.estadiasur.estadiasur.model.Cabana;
import cl.estadiasur.estadiasur.model.Departamento;
import cl.estadiasur.estadiasur.repository.AlojamientoRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

public class FormularioController {

    private static final String TIPO_CABANA = "Cabaña/Casa";
    private static final String TIPO_DEPARTAMENTO = "Departamento";

    @FXML private Label lblTitulo;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtTitulo;
    @FXML private TextField txtNoches;
    @FXML private TextField txtTarifa;
    @FXML private GridPane gridCabana;
    @FXML private TextField txtCapacidad;
    @FXML private CheckBox chkTerraza;
    @FXML private GridPane gridDepartamento;
    @FXML private TextField txtPiso;
    @FXML private CheckBox chkEstacionamiento;
    @FXML private ComboBox<Anfitrion> cmbAnfitrion;
    @FXML private CheckBox chkNuevoAnfitrion;
    @FXML private GridPane gridNuevoAnfitrion;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombreAnfitrion;
    @FXML private TextField txtTelefono;
    @FXML private Label lblError;
    @FXML private Button btnGuardar;

    private AlojamientoRepository repositorio;
    private Alojamiento enEdicion;      // null = modo registro
    private boolean guardado;
    private String mensajeResultado;

    @FXML
    private void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList(TIPO_CABANA, TIPO_DEPARTAMENTO));
        cmbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());
        chkNuevoAnfitrion.selectedProperty().addListener((obs, anterior, actual) -> actualizarModoAnfitrion());
        actualizarCamposPorTipo();
        actualizarModoAnfitrion();
    }

    // Lo llama PrincipalController justo después de cargar el FXML: así se transfieren los datos
    public void configurar(AlojamientoRepository repositorio, Alojamiento alojamiento) {
        this.repositorio = repositorio;
        this.enEdicion = alojamiento;
        try {
            cmbAnfitrion.setItems(FXCollections.observableArrayList(repositorio.listarAnfitriones()));
        } catch (PersistenciaException e) {
            mostrarError("No se pudo cargar la lista de anfitriones: " + e.getMessage());
        }
        if (alojamiento != null) {
            cargarDatos(alojamiento);
        }
    }

    public boolean isGuardado() { return guardado; }
    public String getMensajeResultado() { return mensajeResultado; }

    // ---------- RF6: solo se habilitan los datos propios del tipo elegido ----------
    private void actualizarCamposPorTipo() {
        String tipo = cmbTipo.getValue();
        gridCabana.setDisable(!TIPO_CABANA.equals(tipo));
        gridDepartamento.setDisable(!TIPO_DEPARTAMENTO.equals(tipo));
    }

    private void actualizarModoAnfitrion() {
        boolean nuevo = chkNuevoAnfitrion.isSelected();
        cmbAnfitrion.setDisable(nuevo);
        gridNuevoAnfitrion.setDisable(!nuevo);
    }

    // ---------- RF4: el formulario se abre con los datos cargados ----------
    private void cargarDatos(Alojamiento a) {
        lblTitulo.setText("Editar alojamiento");
        btnGuardar.setText("Guardar cambios");
        cmbTipo.setValue(a.getTipo());
        cmbTipo.setDisable(true);          // el tipo no se cambia
        txtCodigo.setText(a.getCodigo());
        txtCodigo.setDisable(true);        // el identificador no es editable
        txtTitulo.setText(a.getTitulo());
        txtNoches.setText(String.valueOf(a.getNoches()));
        txtTarifa.setText(String.valueOf(a.getTarifaBase()));

        if (a instanceof Cabana c) {
            txtCapacidad.setText(String.valueOf(c.getCapacidad()));
            chkTerraza.setSelected(c.isTerrazaQuincho());
        } else if (a instanceof Departamento d) {
            txtPiso.setText(String.valueOf(d.getPiso()));
            chkEstacionamiento.setSelected(d.isEstacionamiento());
        }

        cmbAnfitrion.getItems().stream()
                .filter(h -> h.getRut().equals(a.getAnfitrion().getRut()))
                .findFirst()
                .ifPresent(cmbAnfitrion::setValue);
    }

    // ---------- Acciones ----------
    @FXML
    private void onGuardar() {
        try {
            Anfitrion anfitrion = obtenerAnfitrion();
            Alojamiento alojamiento = construirAlojamiento(anfitrion);
            if (enEdicion == null) {
                repositorio.registrar(alojamiento);
                mensajeResultado = "Alojamiento " + alojamiento.getCodigo() + " registrado correctamente.";
            } else {
                repositorio.actualizar(alojamiento);
                mensajeResultado = "Alojamiento " + alojamiento.getCodigo() + " actualizado correctamente.";
            }
            guardado = true;
            cerrar();
        } catch (ValidacionException | ReglaNegocioException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrar();
    }

    // ---------- Validación y construcción de objetos ----------
    private Anfitrion obtenerAnfitrion() throws ValidacionException {
        if (chkNuevoAnfitrion.isSelected()) {
            Anfitrion nuevo = new Anfitrion(leerTexto(txtRut), leerTexto(txtNombreAnfitrion), leerTexto(txtTelefono));
            boolean yaExiste = cmbAnfitrion.getItems().stream()
                    .anyMatch(h -> h.getRut().equalsIgnoreCase(nuevo.getRut()));
            if (yaExiste) {
                throw new ValidacionException("Ya existe un anfitrión con ese RUT. Selecciónelo de la lista.");
            }
            return nuevo;
        }
        Anfitrion elegido = cmbAnfitrion.getValue();
        if (elegido == null) {
            throw new ValidacionException("Seleccione un anfitrión o registre uno nuevo.");
        }
        return elegido;
    }

    private Alojamiento construirAlojamiento(Anfitrion anfitrion) throws ValidacionException {
        String tipo = cmbTipo.getValue();
        if (tipo == null) {
            throw new ValidacionException("Seleccione el tipo de alojamiento.");
        }
        String codigo = leerTexto(txtCodigo);
        String titulo = leerTexto(txtTitulo);
        int noches = leerEntero(txtNoches, "noches");
        int tarifa = leerEntero(txtTarifa, "tarifa por noche");

        if (TIPO_CABANA.equals(tipo)) {
            int capacidad = leerEntero(txtCapacidad, "capacidad de huéspedes");
            return new Cabana(codigo, titulo, noches, tarifa, anfitrion, capacidad, chkTerraza.isSelected());
        }
        int piso = leerEntero(txtPiso, "piso");
        return new Departamento(codigo, titulo, noches, tarifa, anfitrion, piso, chkEstacionamiento.isSelected());
    }

    private String leerTexto(TextField campo) {
        return campo.getText() == null ? "" : campo.getText().trim();
    }

    private int leerEntero(TextField campo, String nombreCampo) throws ValidacionException {
        String texto = leerTexto(campo);
        if (texto.isEmpty()) {
            throw new ValidacionException("El campo " + nombreCampo + " es obligatorio.");
        }
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            throw new ValidacionException("El campo " + nombreCampo + " debe ser un número entero.");
        }
    }

    // ---------- Auxiliares ----------
    private void mostrarError(String mensaje) {
        lblError.setText(mensaje);
        lblError.setVisible(true);
        lblError.setManaged(true);
    }

    private void cerrar() {
        ((Stage) btnGuardar.getScene().getWindow()).close();
    }
}