package cl.duoc.tallermecanico.controller;

import cl.duoc.tallermecanico.dao.PersistenciaException;
import cl.duoc.tallermecanico.dao.VehiculoDAO;
import cl.duoc.tallermecanico.dao.VehiculoDAOMySQL;
import cl.duoc.tallermecanico.model.Vehiculo;
import cl.duoc.tallermecanico.model.VehiculoCombustion;
import cl.duoc.tallermecanico.model.VehiculoElectrico;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.Locale;

public class MainController {

    private final VehiculoDAO dao = new VehiculoDAOMySQL();
    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtPatente;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtVin;
    @FXML private TextField txtAnioFabricacion;

    @FXML private TextField txtAutonomia;
    @FXML private CheckBox chkBateriaCertificada;
    @FXML private CheckBox chkGarantiaExtendida;

    @FXML private TextField txtCilindrada;
    @FXML private ComboBox<String> cmbCombustible;

    @FXML private Button btnRegistrar;
    @FXML private Button btnCancelar;

    @FXML private TableView<Vehiculo> tabla;
    @FXML private TableColumn<Vehiculo, Integer> colId;
    @FXML private TableColumn<Vehiculo, String> colPatente;
    @FXML private TableColumn<Vehiculo, String> colMarca;
    @FXML private TableColumn<Vehiculo, String> colModelo;
    @FXML private TableColumn<Vehiculo, String> colVin;
    @FXML private TableColumn<Vehiculo, String> colTipo;
    @FXML private TableColumn<Vehiculo, Integer> colAnioFabricacion;
    @FXML private TableColumn<Vehiculo, String> colCosto;

    @FXML private Label lblMensaje;

    private Vehiculo enEdicion;

    @FXML
    private void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList(
                VehiculoElectrico.TIPO,
                VehiculoCombustion.TIPO
        ));
        cmbCombustible.setItems(FXCollections.observableArrayList(
                "Bencina", "Diésel", "Gas (GLP/GNC)"
        ));

        cmbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());

        colId.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getId()));
        colPatente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPatente()));
        colMarca.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMarca()));
        colModelo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getModelo()));
        colVin.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getVin()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colAnioFabricacion.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getAnioFabricacion()));
        colCosto.setCellValueFactory(c ->
                new SimpleStringProperty(formatearCosto(c.getValue().calcularCostoMantencion())));

        tabla.setPlaceholder(new Label("No hay vehículos registrados."));

        limpiarFormulario();
        cargarTabla();
    }

    @FXML
    private void onRegistrar() {
        Vehiculo vehiculo;
        try {
            vehiculo = crearDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (enEdicion == null) {
                dao.insertar(vehiculo);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(vehiculo) + " registrado correctamente.");
            } else {
                vehiculo.setId(enEdicion.getId());
                dao.actualizar(vehiculo);
                cargarTabla();
                limpiarFormulario();
                mostrarExito(describir(vehiculo) + " actualizado correctamente.");
            }
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onEditar() {
        Vehiculo seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un vehículo de la tabla para editar.");
            return;
        }
        enEdicion = seleccionado;

        cmbTipo.setValue(seleccionado.getTipo());
        cmbTipo.setDisable(true);
        txtPatente.setText(seleccionado.getPatente());
        txtMarca.setText(seleccionado.getMarca());
        txtModelo.setText(seleccionado.getModelo());
        txtVin.setText(seleccionado.getVin());
        txtAnioFabricacion.setText(String.valueOf(seleccionado.getAnioFabricacion()));

        if (seleccionado instanceof VehiculoElectrico electrico) {
            txtAutonomia.setText(String.valueOf(electrico.getAutonomia()));
            chkBateriaCertificada.setSelected(electrico.isBateriaCertificada());
            chkGarantiaExtendida.setSelected(electrico.isGarantiaExtendida());
        } else if (seleccionado instanceof VehiculoCombustion combustion) {
            txtCilindrada.setText(String.valueOf(combustion.getCilindrada()));
            cmbCombustible.setValue(combustion.getTipoCombustible());
        }

        btnRegistrar.setText("Guardar cambios");
        btnCancelar.setDisable(false);
        txtPatente.requestFocus();
        mostrarInfo("Editando " + describir(seleccionado) + ". Modifica los datos y presiona Guardar cambios.");
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarInfo("Edición cancelada.");
    }

    @FXML
    private void onEliminar() {
        Vehiculo seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un vehículo de la tabla para eliminar.");
            return;
        }
        try {
            dao.eliminar(seleccionado.getId());
            if (enEdicion != null && enEdicion.getId() == seleccionado.getId()) {
                limpiarFormulario();
            }
            cargarTabla();
            mostrarExito(describir(seleccionado) + " eliminado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private void cargarTabla() {
        try {
            tabla.setItems(FXCollections.observableArrayList(dao.obtenerTodos()));
        } catch (PersistenciaException e) {
            tabla.getItems().clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    private Vehiculo crearDesdeFormulario() {
        String tipo = cmbTipo.getValue();
        if (tipo == null || tipo.isBlank()) {
            throw new IllegalArgumentException("Debes seleccionar si el vehículo es Eléctrico o a Combustión.");
        }

        String patente = txtPatente.getText();
        String marca = txtMarca.getText();
        String modelo = txtModelo.getText();
        String vin = txtVin.getText();
        int anioFabricacion = leerEntero(txtAnioFabricacion.getText(), "Año: debe ser un número entero.");

        if (VehiculoElectrico.TIPO.equals(tipo)) {
            int autonomia = leerEntero(txtAutonomia.getText(), "Autonomía: debe ser un número entero.");
            return new VehiculoElectrico(
                    patente, marca, modelo, vin, anioFabricacion,
                    autonomia, chkBateriaCertificada.isSelected(), chkGarantiaExtendida.isSelected()
            );
        }

        int cilindrada = leerEntero(txtCilindrada.getText(), "Cilindrada: debe ser un número entero (cc).");
        String combustible = cmbCombustible.getValue();
        return new VehiculoCombustion(
                patente, marca, modelo, vin, anioFabricacion,
                cilindrada, combustible
        );
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (Exception e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void actualizarCamposPorTipo() {
        String tipo = cmbTipo.getValue();
        boolean esElectrico = VehiculoElectrico.TIPO.equals(tipo);
        boolean esCombustion = VehiculoCombustion.TIPO.equals(tipo);

        txtAutonomia.setDisable(!esElectrico);
        chkBateriaCertificada.setDisable(!esElectrico);
        chkGarantiaExtendida.setDisable(!esElectrico);

        txtCilindrada.setDisable(!esCombustion);
        cmbCombustible.setDisable(!esCombustion);
    }

    private void limpiarFormulario() {
        enEdicion = null;
        cmbTipo.setDisable(false);
        cmbTipo.setValue(null);
        txtPatente.clear();
        txtMarca.clear();
        txtModelo.clear();
        txtVin.clear();
        txtAnioFabricacion.clear();
        txtAutonomia.clear();
        chkBateriaCertificada.setSelected(false);
        chkGarantiaExtendida.setSelected(false);
        txtCilindrada.clear();
        cmbCombustible.setValue(null);
        btnRegistrar.setText("Registrar");
        btnCancelar.setDisable(true);
        actualizarCamposPorTipo();
        tabla.getSelectionModel().clearSelection();
    }

    private String describir(Vehiculo v) {
        return v.getPatente() + " - " + v.getMarca() + " " + v.getModelo() + " (" + v.getTipo() + ")";
    }

    private String formatearCosto(double costo) {
        return String.format(LOCALE_CL, "$%,.0f", costo);
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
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
