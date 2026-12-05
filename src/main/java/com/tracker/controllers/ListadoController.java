package com.tracker.controllers;

import com.tracker.business.EmpresaServiceImpl;
import com.tracker.business.OfertaServiceImpl;
import com.tracker.common.AppContext;
import com.tracker.common.ContextKeys;
import com.tracker.common.SceneNavegator;
import com.tracker.data.entity.Empresa;
import com.tracker.data.entity.Estado;
import com.tracker.data.entity.FiltroOferta;
import com.tracker.data.entity.Oferta;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.StackedBarChart;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.chart.BarChart;
import javafx.scene.control.Tab;
import lombok.Data;

import java.net.URL;
import java.util.*;

/**
 * Controlador de la vista principal con el listado de candidaturas.
 */
public class ListadoController implements Initializable {
    @FXML
    private TabPane tabpanelmain;
    @FXML
    private Button btnNueva;
    @FXML
    private TableColumn<Oferta,String> cId;
    @FXML
    private TableColumn<Oferta,String> cTitulo;
    @FXML
    private TableColumn<Oferta,String> cEmpresa;
    @FXML
    private TableColumn<Oferta,String> cEstado;
    @FXML
    private TableColumn<Oferta, String> cFechaPostulacion;
    @FXML
    private TableColumn<Oferta,String> cSalario;
    @FXML
    private TableView<Oferta> tCandidaturas;
    @FXML
    private BarChart<TableView<Oferta>, Integer> barcharEstadisticas;
    @FXML
    private Tab tabCandidaturas;

    @FXML
    private Tab tabEstadistica;

    @FXML
    private Button btnFiltrar;
    @FXML
    private Button btnQuitarFiltro;
    @FXML
    private MenuItem menuAñadir;
    @FXML
    private StackedBarChart<Oferta, String> tabbb;
    @FXML
    private MenuItem menuClose;

    @FXML
    private MenuItem menuEliminar;

    @FXML
    private MenuItem menuFiltro;

    @FXML
    private MenuItem menuQuitarFiltro;

    @FXML
    private MenuItem menuVer;

    @FXML
    private PieChart pChartEmpresas;

    @FXML
    private PieChart pChartEstados;

    @FXML
    private BorderPane fondo;
    private OfertaServiceImpl oo;
    private EmpresaServiceImpl oo2;

    /**
     * Crea el controlador del listado.
     */
    public ListadoController() {
    }

    /**
     * Carga las ofertas filtradas o todas, según el estado del contexto, y
     * registra los eventos de la tabla.
     *
     * @param location  ubicación del archivo FXML.
     * @param resources recursos de internacionalización de la vista.
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        oo = (OfertaServiceImpl) AppContext.getInstance().get(ContextKeys.OFERTA_SERVICE);
        oo2 = (EmpresaServiceImpl) AppContext.getInstance().get(ContextKeys.EMPRESA_SERVICE);

        boolean filtrando = Boolean.TRUE.equals(AppContext.getInstance().get(ContextKeys.FILTRA));
        Object guardadas = AppContext.getInstance().get(ContextKeys.OFERTAS_FILTRADAS);
        List<Oferta> datos = filtrando && guardadas instanceof List<?> l
                ? l.stream().map(Oferta.class::cast).toList()
                : oo.listarTodas();

        configurarColumnas();







        fondo.addEventFilter(MouseEvent.MOUSE_PRESSED, event -> {
            Node nodoPulsado = (Node) event.getTarget();
            boolean clicDentroDeTabla = false;

            while (nodoPulsado != null) {
                if (nodoPulsado == tCandidaturas) {
                    clicDentroDeTabla = true;
                    break;
                }
                nodoPulsado = nodoPulsado.getParent();
            }

            if (!clicDentroDeTabla) {
                AppContext.getInstance().put(ContextKeys.SELECCIONADO, null);
                tCandidaturas.getSelectionModel().clearSelection();
            }
        });

        cargarOfertasEnTabla(datos);
        btnQuitarFiltro.setVisible(filtrando);
        menuQuitarFiltro.setDisable(!filtrando);
        tCandidaturas.setOnMouseClicked(event -> {

            if (event.getClickCount() == 2) {
                Oferta seleccionada = tCandidaturas.getSelectionModel().getSelectedItem();
                if (seleccionada != null) {
                    AppContext.getInstance().put(ContextKeys.SELECCIONADO, seleccionada);
                    SceneNavegator.navigateToInjection("Candidatura-view.fxml", "Detalle de Oferta");
                }
            }
        });

        tabpanelmain.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue == tabCandidaturas) {
                tCandidaturas.getSelectionModel().clearSelection();
                tCandidaturas.getItems().clear();
                cargarOfertasEnTabla(datos);

            } else if (newValue == tabEstadistica) {
                calcularEstados();
                calcularEmpresas();


            } ;






        });



    }
    private void calcularEmpresas() {
        ObservableList<PieChart.Data> dat =  FXCollections.observableArrayList();
        for (Empresa e : oo2.listarTodas()) {
            dat.add( new PieChart.Data(e.getNombre(), (long) oo.filtrar(new FiltroOferta(e.getNombre(), null, null, null, null, null, "")).size()));
        }

        double total = 0;
        for (PieChart.Data d : dat) {
            total += d.getPieValue();
        }
        for (PieChart.Data d : dat) {
            double porcentaje = (d.getPieValue() / total) * 100;
            String etiquetaConPorcentaje = String.format("%s (%.1f%%)", d.getName(), porcentaje);
            d.setName(etiquetaConPorcentaje);
        }

        pChartEmpresas.setData(dat);
    }
    private void calcularEstados() {
        ObservableList<PieChart.Data> dat =  FXCollections.observableArrayList();
        for (Estado e : Estado.values()) {
            dat.add( new PieChart.Data(e.name(), (long) oo.filtrar(new FiltroOferta(null, e, null, null, null, null, "")).size()));
        }
        double total = 0;
        for (PieChart.Data d : dat) {
        total += d.getPieValue();
         }
        for (PieChart.Data d : dat) {
        double porcentaje = (d.getPieValue() / total) * 100;
        String etiquetaConPorcentaje = String.format("%s (%.1f%%)", d.getName(), porcentaje);
        d.setName(etiquetaConPorcentaje);
         }

        pChartEstados.setData(dat);
    }

    @FXML
    private void verCandidatura() {
        Oferta seleccionada = tCandidaturas.getSelectionModel().getSelectedItem();
        if (seleccionada != null) {
            AppContext.getInstance().put(ContextKeys.SELECCIONADO, seleccionada);
            SceneNavegator.navigateToInjection("Candidatura-view.fxml", "Detalle de Oferta");
        }
    }

    /**
     * Configura las columnas de la tabla de candidaturas.
     */
    private void configurarColumnas() {

        cId.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getId() != null ? String.valueOf(cell.getValue().getId()) : ""
        ));

        cTitulo.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getTitulo() != null ? cell.getValue().getTitulo() : ""
        ));

        cEmpresa.setCellValueFactory(cell -> {
            Oferta oferta = cell.getValue();
            String nombre = oferta.getIdEmpresa() == null ? ""
                    : oo2.buscarPorId(oferta.getIdEmpresa()).map(Empresa::getNombre).orElse("");
            return new SimpleStringProperty(nombre);
        });

        cEstado.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getEstado() != null ? cell.getValue().getEstado().name() : ""
        ));
        cEstado.setCellFactory(column -> new TableCell<Oferta, String>() {
            @Override
            protected void updateItem(String estado, boolean empty) {
                super.updateItem(estado, empty);

                getStyleClass().removeAll("estado-pendiente", "estado-entrevista", "estado-rechazada", "estado-aceptada");

                if (empty || estado == null) {
                    setText(null);
                } else {
                    setText(estado);
                    switch (estado.toLowerCase()) {
                        case "pendiente" -> getStyleClass().add("estado-pendiente");
                        case "entrevista" -> getStyleClass().add("estado-entrevista");
                        case "rechazada" -> getStyleClass().add("estado-rechazada");
                        case "aceptada" -> getStyleClass().add("estado-aceptada");
                    }
                }
            }
        });


        cFechaPostulacion.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getFechaPostulacion() != null ? cell.getValue().getFechaPostulacion().toString() : ""
        ));

        cSalario.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getSalario() != null ? cell.getValue().getSalario().toPlainString() : ""
        ));

    }

    /**
     * Sustituye el contenido de la tabla por la lista de ofertas indicada.
     *
     * @param ofertas ofertas que se van a mostrar.
     */
    public void cargarOfertasEnTabla(List<Oferta> ofertas) {
        tCandidaturas.getItems().setAll(ofertas);
    }

    /**
     * Abre la vista de filtrado de candidaturas.
     *
     * @param actionEvent evento producido al pulsar el botón.
     */
    @FXML
    public void onClickFiltrar(ActionEvent actionEvent) {
        SceneNavegator.navigateToInjection("filtro-view.fxml","Filtrar");
    }

    /**
     * Quita los filtros aplicados al listado de candidaturas.
     *
     * @param actionEvent evento producido al pulsar el botón.
     */
    @FXML
    public void onClickQuitarFiltro(ActionEvent actionEvent) {
        AppContext.getInstance().put(ContextKeys.FILTRA, false);
        AppContext.getInstance().remove(ContextKeys.OFERTAS_FILTRADAS);
        cargarOfertasEnTabla(oo.listarTodas());
        btnQuitarFiltro.setVisible(false);
        menuQuitarFiltro.setDisable(true);
    }

    /**
     * Abre la vista para añadir una nueva candidatura.
     *
     * @param actionEvent evento producido al pulsar el botón.
     */
    @FXML
    public void onClickNueva(ActionEvent actionEvent) {
        SceneNavegator.navigateToInjection("nuevo-view.fxml","Añadir");
    }

    public void onMenuClose(ActionEvent actionEvent) {
        System.exit(0);
    }
    @FXML
    void eliminarCandidatura(ActionEvent event) {
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("Eliminar candidatura");
        confirmacion.setContentText("¿Se van a eliminar la oferta y sus entrevistas?");
        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            Oferta seleccionada = tCandidaturas.getSelectionModel().getSelectedItem();
            if (seleccionada != null) {
                oo.eliminarConDependencias(seleccionada.getId());
            }
            AppContext.getInstance().put(ContextKeys.SELECCIONADO, null);
            SceneNavegator.navigateToInjection("main-view.fxml", "Página Principal");
        }
    }

}
