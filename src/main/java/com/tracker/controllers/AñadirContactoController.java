package com.tracker.controllers;

import com.tracker.business.ContactoService;
import com.tracker.business.EmpresaService;
import com.tracker.common.AppContext;
import com.tracker.common.ContextKeys;
import com.tracker.common.SceneNavegator;
import com.tracker.data.entity.Empresa;
import com.tracker.exception.ValidacionException;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;

import java.net.URL;
import java.time.LocalDate;
import java.util.ResourceBundle;

public class AñadirContactoController implements Initializable {
    @FXML
    private TextField inpNombre;
    @FXML
    private TextField inpEmail;
    @FXML
    private TextField inpTelefono;

    @FXML
    private TextField inpPuesto;
    @FXML
    private DatePicker dateFechaContacto;
    @FXML
    private Button btnGuardar;
    @FXML
    private Button btnCancelar;
    private EmpresaService empresaService;
    private ContactoService contactoService;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        contactoService = (ContactoService) AppContext.getInstance().get("contactoService");
        empresaService = (EmpresaService) AppContext.getInstance().get("empresaService");
        btnGuardar.setDisable(true);

        inpNombre.textProperty().addListener((observable, oldValue, newValue) -> {
            btnGuardar.setDisable(newValue == null || newValue.isBlank());
        });
    }

    public void onClickGuardar(ActionEvent actionEvent) {
        LocalDate ld = dateFechaContacto.getValue();
        if (ld == null) {
            ld = LocalDate.now();
        }
        try {
            contactoService.crear(((Empresa) AppContext.getInstance().get(ContextKeys.SELECCIONADO)).getId(),
                    inpNombre.getText(),
                    inpEmail.getText(),
                    inpTelefono.getText(),
                    inpPuesto.getText(),
                    ld
            );
            SceneNavegator.navigateToInjection("empresa-view.fxml", "Detalles de Empresa");
        } catch (ValidacionException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText(null);
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }

    public void onClickCancelar(ActionEvent actionEvent) {
        SceneNavegator.navigateToInjection("empresa-view.fxml","Detalles de Empresa");
    }
}
