package com.example.parkingcontrolyouknowperro.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.beans.property.SimpleStringProperty;
import com.example.parkingcontrolyouknowperro.dao.VehiculoRepository;
import com.example.parkingcontrolyouknowperro.model.Auto;
import com.example.parkingcontrolyouknowperro.model.Camioneta;
import com.example.parkingcontrolyouknowperro.model.Cliente;
import com.example.parkingcontrolyouknowperro.model.Vehiculo;

public class ParkControlController {

    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtId, txtPatente, txtRut;
    @FXML private TextField txtPuertas;
    @FXML private ComboBox<String> cbCombustible;
    @FXML private CheckBox chkAutomatico, chkElectrico;
    @FXML private TextField txtCapacidad;
    @FXML private CheckBox chk4x4;

    @FXML private TableView<Vehiculo> tabla;
    @FXML private TableColumn<Vehiculo, String> colId, colTipo, colPatente, colCliente, colEstado, colValor;

    @FXML private Button btnRegistrar, btnEditar, btnEliminar;

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cbFiltroTipo;
    @FXML private Label lblTotalVehiculos;
    @FXML private Label lblRecaudacion;

    private VehiculoRepository repository = new VehiculoRepository();
    private ObservableList<Vehiculo> masterData;
    private FilteredList<Vehiculo> filteredData;
    private Vehiculo vehiculoSeleccionado = null;

    @FXML
    public void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList("Auto", "Camioneta"));
        cbCombustible.setItems(FXCollections.observableArrayList("Bencina", "Diésel", "Eléctrico"));

        if (cbFiltroTipo != null) {
            cbFiltroTipo.setItems(FXCollections.observableArrayList("Todos", "Auto", "Camioneta"));
        }

        colId.setCellValueFactory(new PropertyValueFactory<>("idVehiculo"));
        colPatente.setCellValueFactory(new PropertyValueFactory<>("patente"));
        colEstado.setCellValueFactory(new PropertyValueFactory<>("estado"));

        colTipo.setCellValueFactory(cellData -> {
            Vehiculo v = cellData.getValue();
            String tipo = (v instanceof Auto) ? "Auto" : "Camioneta";
            return new SimpleStringProperty(tipo);
        });

        colCliente.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getCliente().getRut())
        );

        colValor.setCellValueFactory(cellData ->
                new SimpleStringProperty("$" + cellData.getValue().calcularCosto(1))
        );

        tabla.setRowFactory(tv -> new TableRow<Vehiculo>() {
            @Override
            protected void updateItem(Vehiculo item, boolean empty) {
                super.updateItem(item, empty);
                if (item == null || empty) {
                    setStyle("");
                } else if (item.getEstado().equals("Estacionado")) {
                    setStyle("-fx-background-color: #d4edda;");
                } else if (item.getEstado().equals("Pagado")) {
                    setStyle("-fx-background-color: #fff3cd;");
                } else {
                    setStyle("");
                }
            }
        });

        cbTipo.setOnAction(e -> habilitarCamposPorTipo());

        if (txtBuscar != null && cbFiltroTipo != null) {
            txtBuscar.textProperty().addListener((observable, oldValue, newValue) -> aplicarFiltros());
            cbFiltroTipo.valueProperty().addListener((observable, oldValue, newValue) -> aplicarFiltros());
        }

        cargarTabla();

        tabla.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                vehiculoSeleccionado = newSelection;
                cargarDatosEnFormulario(vehiculoSeleccionado);
            }
        });
    }

    private void habilitarCamposPorTipo() {
        String tipo = cbTipo.getValue();
        if (tipo == null) return;

        boolean esAuto = tipo.equals("Auto");

        txtPuertas.setDisable(!esAuto);
        cbCombustible.setDisable(!esAuto);
        chkAutomatico.setDisable(!esAuto);
        chkElectrico.setDisable(!esAuto);
        if (!esAuto) { txtPuertas.clear(); cbCombustible.setValue(null); chkAutomatico.setSelected(false); chkElectrico.setSelected(false); }

        txtCapacidad.setDisable(esAuto);
        chk4x4.setDisable(esAuto);
        if (esAuto) { txtCapacidad.clear(); chk4x4.setSelected(false); }
    }

    @FXML
    public void registrarVehiculo() {
        try {
            if (cbTipo.getValue() == null || txtId.getText().isEmpty() || txtPatente.getText().isEmpty() || txtRut.getText().isEmpty()) {
                mostrarAlerta("Error", "Por favor, complete los campos generales.");
                return;
            }

            Cliente cliente = new Cliente(txtRut.getText(), "Cliente " + txtRut.getText());
            Vehiculo nuevoVehiculo = null;

            if (cbTipo.getValue().equals("Auto")) {
                int puertas = Integer.parseInt(txtPuertas.getText());
                nuevoVehiculo = new Auto(txtId.getText(), txtPatente.getText(), cliente,
                        puertas, cbCombustible.getValue(),
                        chkAutomatico.isSelected(), chkElectrico.isSelected());
            } else {
                double capacidad = Double.parseDouble(txtCapacidad.getText());
                nuevoVehiculo = new Camioneta(txtId.getText(), txtPatente.getText(), cliente,
                        capacidad, chk4x4.isSelected());
            }

            repository.guardarVehiculo(nuevoVehiculo);

            cargarTabla();
            limpiarCampos();
            mostrarAlerta("Éxito", "Vehículo registrado correctamente.");

        } catch (NumberFormatException e) {
            mostrarAlerta("Error de formato", "Asegúrese de ingresar números en N° Puertas y Capacidad.");
        } catch (Exception e) {
            mostrarAlerta("Error", "Ocurrió un error al guardar: " + e.getMessage());
        }
    }

    @FXML
    public void editarVehiculo() {
        if (vehiculoSeleccionado == null) {
            mostrarAlerta("Aviso", "Seleccione un vehículo de la tabla para editar.");
            return;
        }

        try {
            vehiculoSeleccionado.setPatente(txtPatente.getText());

            if (vehiculoSeleccionado instanceof Auto) {
                Auto a = (Auto) vehiculoSeleccionado;
                a.setNroPuertas(Integer.parseInt(txtPuertas.getText()));
                a.setCombustible(cbCombustible.getValue());
                a.setEsAutomatico(chkAutomatico.isSelected());
                a.setEsElectrico(chkElectrico.isSelected());
            } else if (vehiculoSeleccionado instanceof Camioneta) {
                Camioneta c = (Camioneta) vehiculoSeleccionado;
                c.setCapacidad(Double.parseDouble(txtCapacidad.getText()));
                c.setEs4x4(chk4x4.isSelected());
            }

            repository.actualizarVehiculo(vehiculoSeleccionado);
            cargarTabla();
            limpiarCampos();
            mostrarAlerta("Éxito", "Vehículo actualizado correctamente.");

        } catch (NumberFormatException e) {
            mostrarAlerta("Error", "Verifique los datos numéricos.");
        }
    }

    @FXML
    public void eliminarVehiculo() {
        if (vehiculoSeleccionado == null) {
            mostrarAlerta("Aviso", "Seleccione un vehículo de la tabla para eliminar.");
            return;
        }

        repository.eliminarVehiculo(vehiculoSeleccionado.getIdVehiculo());
        cargarTabla();
        limpiarCampos();
        mostrarAlerta("Éxito", "Vehículo eliminado correctamente.");
    }

    @FXML
    public void marcarComoPagado() {
        if (vehiculoSeleccionado == null) {
            mostrarAlerta("Aviso", "Seleccione un vehículo de la tabla para cambiar su estado.");
            return;
        }

        if (vehiculoSeleccionado.getEstado().equals("Pagado")) {
            vehiculoSeleccionado.setEstado("Retirado");
        } else if (vehiculoSeleccionado.getEstado().equals("Estacionado")) {
            vehiculoSeleccionado.setEstado("Pagado");
        } else {
            mostrarAlerta("Aviso", "El vehículo ya se encuentra retirado.");
            return;
        }

        repository.actualizarVehiculo(vehiculoSeleccionado);
        cargarTabla();
        limpiarCampos();
        mostrarAlerta("Éxito", "Estado actualizado a: " + vehiculoSeleccionado.getEstado());
    }

    private void cargarTabla() {
        try {
            masterData = FXCollections.observableArrayList(repository.obtenerTodos());
            filteredData = new FilteredList<>(masterData, p -> true);
            tabla.setItems(filteredData);

            if (lblTotalVehiculos != null && lblRecaudacion != null) {
                actualizarIndicadores();
            }
        } catch (Exception e) {
            System.out.println("Error al cargar tabla: " + e.getMessage());
        }
    }

    private void aplicarFiltros() {
        String textoBusqueda = txtBuscar.getText();
        String tipoFiltro = cbFiltroTipo.getValue();

        filteredData.setPredicate(vehiculo -> {
            if (textoBusqueda != null && !textoBusqueda.isEmpty()) {
                String busquedaLower = textoBusqueda.toLowerCase();
                boolean coincideTexto = vehiculo.getIdVehiculo().toLowerCase().contains(busquedaLower) ||
                        vehiculo.getCliente().getRut().toLowerCase().contains(busquedaLower);
                if (!coincideTexto) return false;
            }

            if (tipoFiltro != null && !tipoFiltro.equals("Todos") && !tipoFiltro.isEmpty()) {
                if (tipoFiltro.equals("Auto") && !(vehiculo instanceof Auto)) return false;
                if (tipoFiltro.equals("Camioneta") && !(vehiculo instanceof Camioneta)) return false;
            }

            return true;
        });

        if (lblTotalVehiculos != null && lblRecaudacion != null) {
            actualizarIndicadores();
        }
    }

    private void actualizarIndicadores() {
        int cantidad = filteredData.size();
        double totalRecaudado = 0;

        for (Vehiculo v : filteredData) {
            totalRecaudado += v.calcularCosto(1);
        }

        lblTotalVehiculos.setText("Total Vehículos: " + cantidad);
        lblRecaudacion.setText("Recaudación Total: $" + totalRecaudado);
    }

    private void cargarDatosEnFormulario(Vehiculo v) {
        txtId.setText(v.getIdVehiculo());
        txtPatente.setText(v.getPatente());
        txtRut.setText(v.getCliente().getRut());

        if (v instanceof Auto) {
            cbTipo.setValue("Auto");
            habilitarCamposPorTipo();
            Auto a = (Auto) v;
            txtPuertas.setText(String.valueOf(a.getNroPuertas()));
            cbCombustible.setValue(a.getCombustible());
            chkAutomatico.setSelected(a.isEsAutomatico());
            chkElectrico.setSelected(a.isEsElectrico());
        } else {
            cbTipo.setValue("Camioneta");
            habilitarCamposPorTipo();
            Camioneta c = (Camioneta) v;
            txtCapacidad.setText(String.valueOf(c.getCapacidad()));
            chk4x4.setSelected(c.isEs4x4());
        }
    }

    @FXML
    public void limpiarCampos() {
        txtId.clear();
        txtPatente.clear();
        txtRut.clear();
        txtPuertas.clear();
        txtCapacidad.clear();
        cbTipo.setValue(null);
        cbCombustible.setValue(null);
        chkAutomatico.setSelected(false);
        chkElectrico.setSelected(false);
        chk4x4.setSelected(false);

        habilitarCamposPorTipo();
        vehiculoSeleccionado = null;
        tabla.getSelectionModel().clearSelection();
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}