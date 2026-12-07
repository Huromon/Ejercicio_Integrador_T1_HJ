package com.tracker.controllers;

import com.tracker.business.EmpresaService;
import com.tracker.business.NotaService;
import com.tracker.business.OfertaService;
import com.tracker.common.AppContext;
import com.tracker.common.ContextKeys;
import com.tracker.common.SceneNavegator;
import com.tracker.data.entity.Empresa;
import com.tracker.data.entity.Estado;
import com.tracker.data.entity.Oferta;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;

import java.math.BigDecimal;
import java.net.URL;
import java.time.LocalDate;
import java.util.ResourceBundle;

/**
 * Controlador de la vista para añadir una nueva candidatura.
 */
public class AñadirController implements Initializable {

    @FXML
    private Button btnAñadir;

    @FXML
    private Button btnCancelar;

    @FXML
    private ChoiceBox<String> choiceboxEstado;

    @FXML
    private DatePicker dateFechaPostulacion;

    @FXML
    private TextArea inpDesc;

    @FXML
    private ComboBox<String> inpEmpresa;

    @FXML
    private TextField inpEnlace;

    @FXML
    private TextField inpNotas;

    @FXML
    private TextField inpSalario;

    @FXML
    private TextField inpTitulo;

    /**
     * Inicializa los componentes de la vista una vez cargada.
     *
     * @param location  ubicación del archivo FXML.
     * @param resources recursos de internacionalización de la vista.
     */
    @Override
    public void initialize(URL location, ResourceBundle resources) {

        btnAñadir.setDisable(true);
        choiceboxEstado.getItems().addAll(
                "Pendiente",
                "Entrevista",
                "Aceptada",
                "Rechazada"
        );
        EmpresaService empresaService = (EmpresaService) AppContext.getInstance().get(ContextKeys.EMPRESA_SERVICE);
        inpEmpresa.setEditable(true);
        for (Empresa e : empresaService.listarTodas()) {
            inpEmpresa.getItems().add(e.getNombre());
        }
        choiceboxEstado.getSelectionModel().selectFirst();
        inpEmpresa.getSelectionModel().selectFirst();
        inpEmpresa.getEditor().textProperty().addListener((observable, oldValue, newValue) -> {
            comprobar();
        });
        dateFechaPostulacion.valueProperty().addListener((observable, oldValue, newValue) -> {
        comprobar();
        });

        inpTitulo.textProperty().addListener((observable, oldValue, newValue) -> {
            comprobar();
        });
        inpSalario.textProperty().addListener((observable, oldValue, newValue) -> {
            if (inpSalario.isFocused()) {
                configurarSoloDecimales(inpSalario);
            }

            comprobar();
        });
        comprobar();
    }

    /**
     * Configura un campo de texto para admitir solo decimales con dos cifras.
     *
     * @param textField campo que se va a configurar.
     */
    private void configurarSoloDecimales(TextField textField) {
        textField.setTextFormatter(new javafx.scene.control.TextFormatter<>(change -> {
            String nuevoTexto = change.getControlNewText();

            if (nuevoTexto.matches("\\d*(\\.\\d{0,2})?")) {
                return change;
            }
            return null;
        }));
    }
    /**
     * Da de alta la oferta con los datos de la vista y vuelve al listado.
     *
     * @param actionEvent evento producido al pulsar el botón.
     */
    public void onClickAñadir(ActionEvent actionEvent) {

        OfertaService ofertaService = (OfertaService) AppContext.getInstance().get(ContextKeys.OFERTA_SERVICE);
        EmpresaService empresaService = (EmpresaService) AppContext.getInstance().get(ContextKeys.EMPRESA_SERVICE);
        String nombreEmpresa = inpEmpresa.getEditor().getText().trim();
        if (nombreEmpresa.isEmpty()) {
            return;
        }
        Empresa empresa = empresaService.buscarPorNombre(nombreEmpresa).orElseGet(() ->
                empresaService.crear(nombreEmpresa, null, null,null));
        Integer idEmpresa = empresa.getId();
        if (idEmpresa != null && ofertaService != null) {
            Oferta oferta = ofertaService.crear(
                    idEmpresa,
                    inpTitulo.getText(),
                    inpDesc.getText().isEmpty() ? "" : inpDesc.getText(),
                    Estado.valueOf(choiceboxEstado.getValue().toUpperCase()),
                    dateFechaPostulacion.getValue(),
                    inpEnlace.getText().isEmpty() ? "" : inpEnlace.getText(),
                    inpSalario.getText().isEmpty() ? BigDecimal.ZERO : new BigDecimal(inpSalario.getText())
            );
            guardarNotaInicial(oferta);

            SceneNavegator.navigateToInjection("main-view.fxml", "Página Principal");
        }


    }

    /**
     * Cancela el alta y vuelve al listado de candidaturas.
     *
     * @param actionEvent evento producido al pulsar el botón.
     */
    public void onClickCancelar(ActionEvent actionEvent) {
        SceneNavegator.navigateToInjection("main-view.fxml", "Página Principal");
    }

    /**
     * Habilita el botón de alta solo cuando hay título, fecha y empresa.
     */
    public void comprobar() {
        String nombreEmpresa = inpEmpresa.getEditor().getText().trim();
        if (inpTitulo.getText().isEmpty() || dateFechaPostulacion.getValue() == null || nombreEmpresa.isEmpty()) {
            btnAñadir.setDisable(true);
        } else {
            btnAñadir.setDisable(false);
        }
    }

    /**
     * Crea la nota inicial de la oferta cuando se ha informado en el formulario.
     *
     * @param oferta oferta recién creada.
     */
    private void guardarNotaInicial(Oferta oferta) {
        if (oferta == null || oferta.getId() == null || inpNotas.getText() == null || inpNotas.getText().isBlank()) {
            return;
        }
        NotaService notaService = (NotaService) AppContext.getInstance().get(ContextKeys.NOTA_SERVICE);
        if (notaService != null) {
            notaService.crear(oferta.getId(), inpNotas.getText().trim(), LocalDate.now());
        }
    }



}
