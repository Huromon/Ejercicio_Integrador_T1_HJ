package com.tracker.controllers;

import com.tracker.business.EmpresaService;
import com.tracker.business.EstadisticaService;
import com.tracker.business.OfertaService;
import com.tracker.common.AppContext;
import com.tracker.common.ContextKeys;
import com.tracker.common.SceneNavegator;
import com.tracker.data.entity.*;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.control.Tab;
import javafx.scene.layout.StackPane;
import lombok.Data;

import java.net.URL;
import java.time.LocalDate;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.*;

/**
 * Controlador de la vista principal con el listado de candidaturas.
 */
public class ListadoController implements Initializable {
    @FXML
    private TableView<Empresa> tEmpresas;
    @FXML
    private BorderPane fondoB;
    @FXML
    private Tab tabEmpresa;
    @FXML
    private Button btnNuevaEmpresa;
    @FXML
    private TableColumn<Empresa,String> cFechaRegistro;
    @FXML
    private TableColumn<Empresa,String>  cWeb;
    @FXML
    private TableColumn<Empresa,String>  cSector;
    @FXML
    private TableColumn<Empresa,String>  cNombreEmpresa;
    @FXML
    private TableColumn<Empresa,String>  cIdEmp;
    @FXML
    private StackedBarChart<String, Number> graficoMes;
    @FXML
    private CategoryAxis ejeX;
    @FXML
    private NumberAxis ejeY;
    @FXML
    private PieChart pChartmesPostulacion;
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
    private PieChart pChartAceptadas;

    @FXML
    private BorderPane fondo;
    private OfertaService oo;
    private EstadisticaService eos;
    private EmpresaService esv;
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
        oo = (OfertaService) AppContext.getInstance().get(ContextKeys.OFERTA_SERVICE);
        eos = (EstadisticaService)  AppContext.getInstance().get(ContextKeys.ESTADISTICA_SERVICE);
        esv = (EmpresaService)  AppContext.getInstance().get(ContextKeys.EMPRESA_SERVICE);
        boolean filtrando = Boolean.TRUE.equals(AppContext.getInstance().get(ContextKeys.FILTRA));
        Object guardadas = AppContext.getInstance().get(ContextKeys.OFERTAS_FILTRADAS);
        List<Oferta> datos = filtrando && guardadas instanceof List<?> l
                ? l.stream().map(Oferta.class::cast).toList()
                : oo.listarTodas();
        List<Empresa> datosEmpresa =  esv.listarTodas();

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
        fondoB.addEventFilter(MouseEvent.MOUSE_PRESSED, event -> {
            Node nodoPulsado = (Node) event.getTarget();
            boolean clicDentroDeTabla = false;

            while (nodoPulsado != null) {
                if (nodoPulsado == tEmpresas) {
                    clicDentroDeTabla = true;
                    break;
                }
                nodoPulsado = nodoPulsado.getParent();
            }

            if (!clicDentroDeTabla) {
                AppContext.getInstance().put(ContextKeys.SELECCIONADO, null);
                tEmpresas.getSelectionModel().clearSelection();
            }
        });
        calcularEmpresas();
        calcularAceptada();
        calcularMes();
        cargarEmpresasEnTabla(datosEmpresa);
        cargarOfertasEnTabla(datos);
        btnQuitarFiltro.setVisible(filtrando);
        menuQuitarFiltro.setDisable(!filtrando);

        tCandidaturas.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, newValue) -> actualizarMenus());
        tEmpresas.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, newValue) -> actualizarMenus());
        tCandidaturas.setOnMouseClicked(event -> {

            if (event.getClickCount() == 2) {
                Oferta seleccionada = tCandidaturas.getSelectionModel().getSelectedItem();
                if (seleccionada != null) {
                    AppContext.getInstance().put(ContextKeys.SELECCIONADO, seleccionada);
                    SceneNavegator.navigateToInjection("Candidatura-view.fxml", "Detalle de Oferta");
                }
            }
        });
        tEmpresas.setOnMouseClicked(event -> {

            if (event.getClickCount() == 2) {
                Empresa seleccionada = tEmpresas.getSelectionModel().getSelectedItem();
                if (seleccionada != null) {
                    AppContext.getInstance().put(ContextKeys.SELECCIONADO, seleccionada);
                    SceneNavegator.navigateToInjection("empresa-view.fxml", "Detalle de Empresa");
                }
            }
        });

        tabpanelmain.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue == tabCandidaturas) {
                AppContext.getInstance().put(ContextKeys.SELECCIONADO, null);
                tCandidaturas.getSelectionModel().clearSelection();
                tCandidaturas.getItems().clear();
                cargarOfertasEnTabla(datos);
            } else if (newValue == tabEstadistica) {
                AppContext.getInstance().put(ContextKeys.SELECCIONADO, null);
                tCandidaturas.getSelectionModel().clearSelection();
                tEmpresas.getSelectionModel().clearSelection();
            } else if (newValue == tabEmpresa) {
                AppContext.getInstance().put(ContextKeys.SELECCIONADO, null);
                tEmpresas.getSelectionModel().clearSelection();
                tEmpresas.getItems().clear();
                cargarEmpresasEnTabla(datosEmpresa);
            }
            actualizarMenus();
        });

        actualizarMenus();



    }

    /**
     * Rellena el gráfico de empresas con el número total de ofertas de cada una.
     */
    private void calcularEmpresas() {
        ObservableList<PieChart.Data> datos = FXCollections.observableArrayList();
        for (OfertasPorEmpresa empresa : eos.ofertasPorEmpresa()) {
            String etiqueta = String.format("%s (%d)", empresa.empresa(), empresa.total());
            datos.add(new PieChart.Data(etiqueta, empresa.total()));
        }
        pChartEmpresas.setData(datos);

    }
    private void calcularMes() {
        graficoMes.getData().clear();
        graficoMes.setAnimated(false);

        Map<Integer, Map<Integer, Integer>> conteoPorMesYAnio = new TreeMap<>();
        Map<Integer, Integer> totalPorAnio = new TreeMap<>();

        for (Oferta e : oo.listarTodas()) {
            if (e.getFechaPostulacion() != null) {
                int anio = e.getFechaPostulacion().getYear();
                int mesNum = e.getFechaPostulacion().getMonthValue();

                conteoPorMesYAnio
                        .computeIfAbsent(mesNum, k -> new HashMap<>())
                        .merge(anio, 1, Integer::sum);

                totalPorAnio.merge(anio, 1, Integer::sum);
            }
        }

        ObservableList<String> categoriasAnios = FXCollections.observableArrayList();
        for (Map.Entry<Integer, Integer> entry : totalPorAnio.entrySet()) {
            categoriasAnios.add("Año: " + entry.getKey() + " (Total: " + entry.getValue() + ")");
        }
        ejeX.setCategories(categoriasAnios);

        Locale espanol = Locale.forLanguageTag("es-ES");

        for (Map.Entry<Integer, Map<Integer, Integer>> entradaMes : conteoPorMesYAnio.entrySet()) {
            int mesNum = entradaMes.getKey();
            Map<Integer, Integer> datosPorAnio = entradaMes.getValue();

            XYChart.Series<String, Number> series = new XYChart.Series<>();

            String nombreMes = Month.of(mesNum).getDisplayName(TextStyle.FULL, espanol);
            nombreMes = nombreMes.substring(0, 1).toUpperCase() + nombreMes.substring(1);
            series.setName(nombreMes);

            for (Map.Entry<Integer, Integer> entryAnio : totalPorAnio.entrySet()) {
                int anio = entryAnio.getKey();
                int totalAnio = entryAnio.getValue();

                String etiquetaX = "Año: " + anio + " (Total: " + totalAnio + ")";
                int totalMes = datosPorAnio.getOrDefault(anio, 0);

                XYChart.Data<String, Number> dato = new XYChart.Data<>(etiquetaX, totalMes);
                series.getData().add(dato);
            }

            graficoMes.getData().add(series);

            for (XYChart.Data<String, Number> dato : series.getData()) {
                int valor = dato.getYValue().intValue();

                if (valor > 0 && dato.getNode() instanceof StackPane barraNodo) {
                    Label etiquetaValor = new Label(String.valueOf(valor));
                    etiquetaValor.setStyle("-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 11px;");

                    barraNodo.getChildren().add(etiquetaValor);

                    Tooltip.install(barraNodo, new Tooltip(series.getName() + ": " + valor));
                }
            }
        }
    }

    private void calcularAceptada() {
        String resultado = "0";
        ObservableList<PieChart.Data> datos = FXCollections.observableArrayList();

        for (ResumenEstado e : eos.resumenEstados()) {


            String etiqueta = String.format("%s (%d)", e.estado().name(), e.total());
            datos.add(new PieChart.Data(etiqueta, e.total()));
            if (e.estado() == Estado.ACEPTADA ){
                resultado = String.valueOf( e.porcentaje());
            }

        }

        pChartAceptadas.setData(datos);
        for (PieChart.Data seccion : pChartAceptadas.getData()) {



            if (seccion.getName().startsWith("ACEPTADA")) {
                seccion.getNode().setStyle("-fx-pie-color: #6ab659;"); // Morado
            }else{
                seccion.getNode().setStyle("-fx-pie-color: #e10e27");
            }

        }
        if (resultado.length() > 4) {
            resultado = resultado.substring(0, 4);
        }

        pChartAceptadas.setTitle("Aceptadas: "+resultado+"%" );

    }



    @FXML
    private void verCandidatura() {
        Oferta seleccionada = tCandidaturas.getSelectionModel().getSelectedItem();
        if (seleccionada != null) {
            AppContext.getInstance().put(ContextKeys.SELECCIONADO, seleccionada);
            SceneNavegator.navigateToInjection("Candidatura-view.fxml", "Detalle de Oferta");
        }
    }
    @FXML
    private void verEmpresa() {
        Empresa seleccionada = tEmpresas.getSelectionModel().getSelectedItem();
        if (seleccionada != null) {
            AppContext.getInstance().put(ContextKeys.SELECCIONADO, seleccionada);
            SceneNavegator.navigateToInjection("empresa-view.fxml", "Detalle de Empresa");
        }
    }

    /**
     * Configura las columnas de la tabla de candidaturas.
     */
    private void configurarColumnas() {

        cIdEmp.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getId() != null ? String.valueOf(cell.getValue().getId()) : ""
        ));
        cNombreEmpresa.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getNombre() != null ? String.valueOf(cell.getValue().getNombre()) : ""
        ));
        cSector.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getSector() != null ? String.valueOf(cell.getValue().getSector()) : ""
        ));
        cWeb.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getWeb() != null ? String.valueOf(cell.getValue().getWeb()) : ""
        ));
        cFechaRegistro.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getFechaRegistro() != null ? String.valueOf(cell.getValue().getFechaRegistro()) : ""
        ));
        cId.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getId() != null ? String.valueOf(cell.getValue().getId()) : ""
        ));

        cTitulo.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getTitulo() != null ? cell.getValue().getTitulo() : ""
        ));

        cEmpresa.setCellValueFactory(cell -> {
            Empresa empresa = cell.getValue().getEmpresa();
            String nombre = empresa == null || empresa.getNombre() == null ? "" : empresa.getNombre();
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
    public void cargarEmpresasEnTabla(List<Empresa> empresas) {
        tEmpresas.getItems().setAll(empresas);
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
        actualizarMenus();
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
            SceneNavegator.navigateToInjection("main-view.fxml","Página Principal");
        }

    }
    @FXML
    void eliminarEmpresa(ActionEvent event) {
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("Eliminar Empresa");
        confirmacion.setContentText("¿Se van a eliminar la empresa y sus contactos?");
        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            Empresa seleccionada = tEmpresas.getSelectionModel().getSelectedItem();
            if (seleccionada != null) {
                esv.eliminar(seleccionada.getId());
            }
            AppContext.getInstance().put(ContextKeys.SELECCIONADO, null);
            SceneNavegator.navigateToInjection("main-view.fxml","Página Principal");
            tabpanelmain.getSelectionModel().select(1);
        }
    }

    public void onClickNuevaEmpresa(ActionEvent actionEvent) {
        SceneNavegator.navigateToInjection("crearempresa-view.fxml","Añadir");
    }

    public void onCrear(ActionEvent actionEvent) {
        if(tabpanelmain.getSelectionModel().getSelectedItem() == tabEmpresa) {
            onClickNuevaEmpresa(actionEvent);
        }else if(tabpanelmain.getSelectionModel().getSelectedItem() == tabCandidaturas) {
            onClickNueva(actionEvent);
        }
    }

    public void Ver(ActionEvent actionEvent) {
        if(tabpanelmain.getSelectionModel().getSelectedItem() == tabEmpresa) {
            verEmpresa();
        }else if(tabpanelmain.getSelectionModel().getSelectedItem() == tabCandidaturas) {
            verCandidatura();
        }
    }

    public void Eliminar(ActionEvent actionEvent) {
        if(tabpanelmain.getSelectionModel().getSelectedItem() == tabEmpresa) {
            eliminarEmpresa(actionEvent);
        }else if(tabpanelmain.getSelectionModel().getSelectedItem() == tabCandidaturas) {
           eliminarCandidatura(actionEvent);
        }
    }

    /**
     * Actualiza el estado de los menús según la pestaña y la selección actual.
     */
    private void actualizarMenus() {
        Tab seleccionada = tabpanelmain.getSelectionModel().getSelectedItem();
        boolean enCandidaturas = seleccionada == tabCandidaturas;
        boolean enEmpresas = seleccionada == tabEmpresa;
        boolean enEstadisticas = seleccionada == tabEstadistica;

        menuAñadir.setDisable(enEstadisticas);
        menuFiltro.setDisable(!enCandidaturas);
        menuQuitarFiltro.setDisable(!enCandidaturas || !Boolean.TRUE.equals(AppContext.getInstance().get(ContextKeys.FILTRA)));

        boolean haySeleccion = false;
        if (enCandidaturas) {
            haySeleccion = tCandidaturas.getSelectionModel().getSelectedItem() != null;
        } else if (enEmpresas) {
            haySeleccion = tEmpresas.getSelectionModel().getSelectedItem() != null;
        }
        menuVer.setDisable(!haySeleccion);
        menuEliminar.setDisable(!haySeleccion);
    }
}
