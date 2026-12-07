package com.tracker.controllers;

import com.tracker.business.EmpresaService;
import com.tracker.common.AppContext;
import com.tracker.common.ContextKeys;
import com.tracker.common.SceneNavegator;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

import java.net.URL;
import java.util.ResourceBundle;

public class CrearEmpresaController  implements Initializable {

    @FXML
   private Label lblMensajeError;
    @FXML
    private Button btnCancelar;
    @FXML
    private Button btnGuardar;
    @FXML
    private DatePicker datePickerRegistro;
    @FXML
    private TextField txtWeb;
    @FXML
    private TextField txtSector;
    @FXML
    private TextField txtNombre;
    private EmpresaService empresaService;
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        btnGuardar.setDisable(true);
        empresaService = (EmpresaService) AppContext.getInstance().get(ContextKeys.EMPRESA_SERVICE);
        txtNombre.textProperty().addListener((observable, oldValue, newValue) -> {
            if (txtNombre.getText().isEmpty()) {
                btnGuardar.setDisable(true);
            }else{
                btnGuardar.setDisable(false);
            }
        });
    }
    @FXML
    public void onClickCancelar(ActionEvent actionEvent) {
        SceneNavegator.navigateToInjection("main-view.fxml", "Página Principal");
    }
    @FXML
    public void onClickCrear(ActionEvent actionEvent) {
        try {
            empresaService.crear(txtNombre.getText(), txtSector.getText(), txtWeb.getText(), datePickerRegistro.getValue());
            SceneNavegator.navigateToInjection("main-view.fxml", "Página Principal");
        } catch (RuntimeException e) {
            lblMensajeError.setText(e.getMessage());
        }
    }
}
