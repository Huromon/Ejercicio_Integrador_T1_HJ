package com.tracker.controllers;

import com.tracker.business.EntrevistaService;
import com.tracker.business.NotaService;
import com.tracker.business.OfertaService;
import com.tracker.common.AppContext;
import com.tracker.common.ContextKeys;
import com.tracker.common.SceneNavegator;
import com.tracker.data.entity.*;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;

import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;

/**
 * Controlador de la vista con el detalle de una candidatura.
 */
public class DetallesController implements Initializable {
    @FXML
    private Button btnAñadirEntrevista;

    @FXML
    private Button btnEliminar;

    @FXML
    private Button btnEliminarEntrevista;

    @FXML
    private Button btnModificar;

    @FXML
    private Button btnVolver;

    @FXML
    private BorderPane fondo;


    @FXML
    private RadioButton radAceptada;

    @FXML
    private RadioButton radEntrevista;

    @FXML
    private RadioButton radPendiennte;

    @FXML
    private RadioButton radRechazada;

    @FXML
    private Label txtDescripcion;

    @FXML
    private Label txtEmpresa;

    @FXML
    private Label txtFechaPostulacion;

    @FXML
    private Label txtID;

    @FXML
    private Label txtNotas;

    @FXML
    private Label txtSalario;

    @FXML
    private Label txtTitulo;

    @FXML private ListView<Entrevista> listEntrevistas;


    private Oferta oferta; // Tu oferta actual cargada en DetallesController
    private EntrevistaService entrevistaService;
    private OfertaService oo;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        oo = (OfertaService)  AppContext.getInstance().get(ContextKeys.OFERTA_SERVICE);

        entrevistaService = (EntrevistaService) AppContext.getInstance().get(ContextKeys.ENTREVISTA_SERVICE);
        if (entrevistaService == null) {
            entrevistaService = (EntrevistaService) AppContext.getInstance().get("entrevistaService");
        }

        btnEliminarEntrevista.setDisable(true);
        configurarCeldasEntrevistas();

        if (oferta != null && entrevistaService != null) {
         //   cargarEntrevistas();
        }

        listEntrevistas.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                AppContext.getInstance().put("entrevistaSeleccionada", newVal);
                btnEliminarEntrevista.setDisable(false);
            } else {
                btnEliminarEntrevista.setDisable(true);
            }
        });

        fondo.addEventFilter(MouseEvent.MOUSE_PRESSED, event -> {
            Node nodoPulsado = (Node) event.getTarget();
            boolean clicProtegido = false;

            while (nodoPulsado != null) {
                if (nodoPulsado == listEntrevistas || nodoPulsado == btnEliminarEntrevista) {
                    clicProtegido = true;
                    break;
                }
                nodoPulsado = nodoPulsado.getParent();
            }

            if (!clicProtegido) {
                AppContext.getInstance().put("entrevistaSeleccionada", null);
                listEntrevistas.getSelectionModel().clearSelection();
                btnEliminarEntrevista.setDisable(true);
            }
        });
    }
    @FXML
    void onAceptada (ActionEvent event){
        radAceptada.setSelected(true);
        radPendiennte.setSelected(false);
        radRechazada.setSelected(false);
        radEntrevista.setSelected(false);
    }

    /**
     * Selecciona el estado entrevista.
     *
     * @param event evento producido al pulsar el botón.
     */
    @FXML
    void onEntrevista (ActionEvent event){
        radAceptada.setSelected(false);
        radPendiennte.setSelected(false);
        radRechazada.setSelected(false);
        radEntrevista.setSelected(true);
    }

    /**
     * Selecciona el estado pendiente.
     *
     * @param event evento producido al pulsar el botón.
     */
    @FXML
    void onPendiente (ActionEvent event){
        radAceptada.setSelected(false);
        radPendiennte.setSelected(true);
        radRechazada.setSelected(false);
        radEntrevista.setSelected(false);
    }

    /**
     * Selecciona el estado rechazado.
     *
     * @param event evento producido al pulsar el botón.
     */
    @FXML
    void onRechazada (ActionEvent event){
        radAceptada.setSelected(false);
        radPendiennte.setSelected(false);
        radRechazada.setSelected(true);
        radEntrevista.setSelected(false);
    }

    /**
     * Pide confirmación antes de eliminar la oferta y sus entrevistas.
     *
     * @param event evento producido al pulsar el botón.
     */
    @FXML
    void onClickEliminar (ActionEvent event){
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("Eliminar candidatura");
        confirmacion.setContentText("¿Se van a eliminar la oferta y sus entrevistas?");
        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            Oferta seleccionada = (Oferta) AppContext.getInstance().get(ContextKeys.SELECCIONADO);
            if (seleccionada != null) {
                oo.eliminarConDependencias(seleccionada.getId());
            }
        }
    }


    @FXML
    void onClickModificar (ActionEvent event){
        if (oo == null) {
            return;
        }
        Oferta seleccionada = (Oferta) AppContext.getInstance().get(ContextKeys.SELECCIONADO);
        if (seleccionada == null) {
            return;
        }
        Estado actual = seleccionada.getEstado();
        if (radPendiennte.isSelected()) {
            if (actual == Estado.PENDIENTE) {
                ningúnCambio();
            } else {
                oo.cambiarEstado(seleccionada.getId(), Estado.PENDIENTE);
                confirmarModificacion();
                seleccionada.setEstado(Estado.PENDIENTE);
            }
        } else if (radEntrevista.isSelected()) {
            if (actual == Estado.ENTREVISTA) {
                ningúnCambio();
            } else {
                oo.cambiarEstado(seleccionada.getId(), Estado.ENTREVISTA);
                confirmarModificacion();
                seleccionada.setEstado(Estado.ENTREVISTA);
            }
        } else if (radAceptada.isSelected()) {
            if (actual == Estado.ACEPTADA) {
                ningúnCambio();
            } else {
                oo.cambiarEstado(seleccionada.getId(), Estado.ACEPTADA);
                confirmarModificacion();
                seleccionada.setEstado(Estado.ACEPTADA);
            }
        } else if (radRechazada.isSelected()) {
            if (actual == Estado.RECHAZADA) {
                ningúnCambio();
            } else {
                oo.cambiarEstado(seleccionada.getId(), Estado.RECHAZADA);
                confirmarModificacion();
                seleccionada.setEstado(Estado.RECHAZADA);
            }
        }
    }

    @FXML
    private static void ningúnCambio() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Aviso");
        alert.setHeaderText(null);
        alert.setContentText("No se ha realizado ningún cambio");
        alert.showAndWait();
    }

    private static void confirmarModificacion() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Aviso");
        alert.setHeaderText(null);
        alert.setContentText("Se ha modificado el estado");
        alert.showAndWait();
    }


    @FXML
    void onClickVolver (ActionEvent event){
        SceneNavegator.navigateToInjection("main-view.fxml", "Página Principal");
    }


    /**
     * Muestra Oferta, Fecha, Tipo y Resultado ignorando ID y Notas.
     */
    private void configurarCeldasEntrevistas() {
        DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy");


        if (AppContext.getInstance().get(ContextKeys.SELECCIONADO) != null) {
            Oferta oferta = (Oferta) AppContext.getInstance().get(ContextKeys.SELECCIONADO);

            String nombreEmpresa = oferta.getEmpresa() != null && oferta.getEmpresa().getNombre() != null
                    ? oferta.getEmpresa().getNombre() : "";
            txtEmpresa.setText(nombreEmpresa);
            txtFechaPostulacion.setText(oferta.getFechaPostulacion() != null ? oferta.getFechaPostulacion().toString() : "");
            txtID.setText(oferta.getId() != null ? oferta.getId().toString() : "");
            //txtNotas.setText(cargarNotas(oferta.getId()));
            txtSalario.setText(oferta.getSalario() != null ? oferta.getSalario().toString() : "No definido");
            txtTitulo.setText(oferta.getTitulo() != null ? oferta.getTitulo() : "");
            txtDescripcion.setText(oferta.getDescripcion() != null ? oferta.getDescripcion() : "Ninguna descripción");

            radAceptada.setSelected(false);
            radEntrevista.setSelected(false);
            radPendiennte.setSelected(false);
            radRechazada.setSelected(false);

           



        }
    }

    public void onClickAñadirEntrevista(ActionEvent actionEvent) {
        SceneNavegator.navigateToInjection("añadirentrevista-view.fxml","Añadir Entrevista");
    }

    public void onClickEliminarEntrevista(ActionEvent actionEvent) {
        
    }
}
