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
import javafx.scene.layout.VBox;

import javax.swing.*;
import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;



/**
 * Controlador de la vista con el detalle de una candidatura.
 */
public class DetallesController implements Initializable {
    @FXML
    private VBox NotasSeccion;
    @FXML
    private Button btnVerNotas;
    @FXML
    private Accordion acorNota;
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
    private NotaService notaService;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        NotasSeccion.setVisible(false);

        oo = (OfertaService)  AppContext.getInstance().get(ContextKeys.OFERTA_SERVICE);
        oferta = (Oferta) AppContext.getInstance().get(ContextKeys.SELECCIONADO);
        notaService = (NotaService) AppContext.getInstance().get(ContextKeys.NOTA_SERVICE);
        System.out.println(oferta.toString());
        entrevistaService = (EntrevistaService) AppContext.getInstance().get(ContextKeys.ENTREVISTA_SERVICE);
        if (entrevistaService == null) {
            entrevistaService = (EntrevistaService) AppContext.getInstance().get(ContextKeys.ENTREVISTA_SERVICE);
        }

        btnEliminarEntrevista.setDisable(true);
        configurarCeldasOferta();
        configurarCeldasLista();
        cargarEntrevistas();


        listEntrevistas.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                AppContext.getInstance().put(ContextKeys.ETREVISTA_SELECIONADO, newVal);
                btnEliminarEntrevista.setDisable(false);
            } else {
                btnEliminarEntrevista.setDisable(true);
            }
        });


        List<Nota> notas = notaService.listarPorOferta(oferta.getId());
        acorNota.getPanes().clear();

        if (notas != null && !notas.isEmpty()) {
            DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy");

            for (Nota nota : notas) {
                TextArea textoNota = new TextArea();
                textoNota.setEditable(false);
                textoNota.setWrapText(true);
                textoNota.setText(nota.getContenido());

                Button btnEliminarNota = new Button("Eliminar");

                VBox vBox = new VBox(5.0);
                vBox.getChildren().addAll(btnEliminarNota, textoNota);

                String tituloFecha = (nota.getFecha() != null)
                        ? nota.getFecha().format(formatoFecha)
                        : "Sin fecha";

                TitledPane tituloNota = new TitledPane(tituloFecha, vBox);

                // Guardar el objeto Nota completo dentro del TitledPane
                tituloNota.setUserData(nota);

                // Acción para eliminar la nota de la BD y del Accordion
                btnEliminarNota.setOnAction(e -> {
                    try {
                        notaService.eliminar(nota.getId());
                        acorNota.getPanes().remove(tituloNota);
                    } catch (Exception ex) {
                        Alert error = new Alert(Alert.AlertType.ERROR);
                        error.setTitle("Error");
                        error.setHeaderText("No se pudo eliminar la nota");
                        error.setContentText(ex.getMessage());
                        error.showAndWait();
                    }
                });

                acorNota.getPanes().add(tituloNota);
            }
        }

        fondo.getRight().managedProperty().bind(NotasSeccion.visibleProperty());


        acorNota.expandedPaneProperty().addListener((observable, oldPane, newPane) -> {
                if (newPane != null) {
                    Nota nota = (Nota) newPane.getUserData();
                    System.out.println(nota.toString());

                } else {
                    // Todos los paneles del acordeón han sido cerrados
                    System.out.println("Ningún panel está desplegado");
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
                AppContext.getInstance().put(ContextKeys.ETREVISTA_SELECIONADO, null);
                listEntrevistas.getSelectionModel().clearSelection();
                btnEliminarEntrevista.setDisable(true);
            }
        });
    }

    private void eliminarNota(Object source) {
        System.out.println(source);

    }

    private void configurarCeldasLista() {
        DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        listEntrevistas.setCellFactory(param -> new ListCell<Entrevista>() {
            @Override
            protected void updateItem(Entrevista e, boolean empty) {
                super.updateItem(e, empty);
                if (empty || e == null) {
                    setText(null);
                } else {
                    String fecha = e.getFecha() != null ? e.getFecha().format(formatoFecha) : LocalDate.now().format(formatoFecha);
                    String tipo = (e.getTipo() != null && !e.getTipo().isBlank()) ? e.getTipo() : "Sin tipo";
                    String resultado = (e.getResultado() != null && !e.getResultado().isBlank()) ? e.getResultado() : "Sin resultado";
                    setText(String.format(
                            " Tipo de entrevista: [ %s ]| Resultado: [ %s ]|[ %s ]",
                             tipo, resultado,fecha
                    ));
                }
            }
        });
    }


    private void cargarEntrevistas() {
        listEntrevistas.getItems().clear();
        if (oferta != null && entrevistaService != null) {
            List<EntrevistaDetalle> entrevistas = entrevistaService.listarPorOferta(oferta.getId());


            if (entrevistas != null) {
                for(EntrevistaDetalle entrevista : entrevistas) {
                entrevistaService.buscarPorId(entrevista.id());
                if (entrevistaService.buscarPorId(entrevista.id()).isPresent()){
                    Optional<Entrevista> entr = null;
                        entr =    entrevistaService.buscarPorId(entrevista.id());
                    listEntrevistas.getItems().add(entr.get());
                }
                }

            }
        }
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
    private void configurarCeldasOferta() {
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
            switch (oferta.getId().toString()) {
                case "ACEPTADA":
                    radAceptada.setSelected(true);
                    break;
                case "RECHAZADA":
                    radRechazada.setSelected(true);
                    break;
                case "ENTREVISTA":
                    radEntrevista.setSelected(true);
                    break;
                case "PENDIENTE":
                    radPendiennte.setSelected(true);
                    break;
                default:
                    radPendiennte.setSelected(true);
            };



           



        }
    }

    public void onClickAñadirEntrevista(ActionEvent actionEvent) {
        SceneNavegator.navigateToInjection("añadirentrevista-view.fxml","Añadir Entrevista");
    }

    public void onClickEliminarEntrevista(ActionEvent actionEvent) {
        Entrevista seleccionado = listEntrevistas.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            seleccionado = (Entrevista) AppContext.getInstance().get(ContextKeys.ETREVISTA_SELECIONADO);
        }

        if (seleccionado != null) {
            try {
                entrevistaService.eliminar(seleccionado.getId());

                AppContext.getInstance().put(ContextKeys.ETREVISTA_SELECIONADO, null);
                listEntrevistas.getSelectionModel().clearSelection();
                listEntrevistas.getItems().clear();

                btnEliminarEntrevista.setDisable(true);
                configurarCeldasOferta();
                cargarEntrevistas();
            } catch (Exception e) {

            }
        }
    }

    public void onVerNotas(ActionEvent actionEvent) {
        if(NotasSeccion.isVisible()){
            NotasSeccion.setVisible(false);
        }else{
            NotasSeccion.setVisible(true);
        }
    }


    @FXML private Button btnAñadirNota;

    /**
     * Carga o recarga todas las notas de la oferta en el Accordion.
     */
    private void cargarNotas() {
        List<Nota> notas = notaService.listarPorOferta(oferta.getId());
        acorNota.getPanes().clear();

        if (notas != null && !notas.isEmpty()) {
            DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy");

            for (Nota nota : notas) {
                TextArea textoNota = new TextArea();
                textoNota.setEditable(false);
                textoNota.setWrapText(true);
                textoNota.setText(nota.getContenido());

                Button btnEliminarNota = new Button("Eliminar");

                VBox vBox = new VBox(5.0);
                vBox.getChildren().addAll(btnEliminarNota, textoNota);

                String tituloFecha = (nota.getFecha() != null)
                        ? nota.getFecha().format(formatoFecha)
                        : "Sin fecha";

                TitledPane tituloNota = new TitledPane(tituloFecha, vBox);
                tituloNota.setUserData(nota);

                btnEliminarNota.setOnAction(e -> {
                    try {
                        notaService.eliminar(nota.getId());
                        cargarNotas();
                    } catch (Exception ex) {
                       // mostrarError("No se pudo eliminar la nota", ex.getMessage());
                    }
                });

                acorNota.getPanes().add(tituloNota);
            }
        }
    }

    /**
     * Crea un TitledPane provisional editable al pulsar "Añadir Nota".
     */
    @FXML
    public void onClickAñadirNota(ActionEvent event) {
        // Evitar abrir más de una nota provisional a la vez
        btnAñadirNota.setDisable(true);

        DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        LocalDate fechaActual = LocalDate.now();

        TextArea textoNuevo = new TextArea();
        textoNuevo.setEditable(true);
        textoNuevo.setWrapText(true);
        textoNuevo.setPromptText("Escribe la nota y pulsa Enter para guardar...");

        VBox vBox = new VBox(5.0);
        vBox.getChildren().add(textoNuevo);

        TitledPane panelProvisional = new TitledPane(fechaActual.format(formatoFecha), vBox);

        // Añadir al acordeón, desplegarlo y darle el foco al TextArea
        acorNota.getPanes().add(panelProvisional);
        acorNota.setExpandedPane(panelProvisional);
        textoNuevo.requestFocus();

        // Bandera para evitar que Enter y pérdida de foco se ejecuten a la vez
        final boolean[] procesado = {false};

        // 1. Detectar pulsación de ENTER (sin Shift para permitir saltos de línea con Shift+Enter)
        textoNuevo.setOnKeyPressed(keyEvent -> {
            if (keyEvent.getCode() == javafx.scene.input.KeyCode.ENTER && !keyEvent.isShiftDown()) {
                keyEvent.consume(); // Evita que se inserte un salto de línea antes de guardar
                if (procesado[0]) return;
                procesado[0] = true;

                String contenido = textoNuevo.getText() != null ? textoNuevo.getText().trim() : "";

                if (!contenido.isEmpty()) {
                    try {

                        notaService.crear(oferta.getId(), contenido, fechaActual); // Ajusta si tu método se llama crear/insertar
                    } catch (Exception ex) {
                       // mostrarError("Error al guardar la nota", ex.getMessage());
                    }
                    cargarNotas();
                } else {
                    acorNota.getPanes().remove(panelProvisional);
                }
                btnAñadirNota.setDisable(false);
            }
        });

        // 2. Detectar cuando se deselecciona (pierde el foco) el TextArea
        textoNuevo.focusedProperty().addListener((obs, estabaEnfocado, estaEnfocado) -> {
            if (estabaEnfocado && !estaEnfocado) {
                if (procesado[0]) return;
                procesado[0] = true;

                // Según lo indicado: si se deselecciona el TextArea, se borra el panel provisional sin añadir nota
                acorNota.getPanes().remove(panelProvisional);
                btnAñadirNota.setDisable(false);
            }
        });
    }

}
