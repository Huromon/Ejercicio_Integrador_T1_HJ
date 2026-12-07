package com.tracker.controllers;

import com.tracker.common.SceneNavegator;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;

import java.net.URL;
import java.util.ResourceBundle;

public class AñadirEntrevistaController  implements Initializable {

    @FXML
    private Button btnCancelar;

    @FXML
    private Button btnGuardar;

    @FXML
    private DatePicker dateFecha;

    @FXML
    private TextField inpResultado;

    @FXML
    private TextField inpTipo;

    @Override
    public void initialize(URL location, ResourceBundle resources){
    btnGuardar.setDisable(true);


    }

    @FXML
    void onClickCancelar(ActionEvent event) {
        SceneNavegator.navigateToInjection("Candidatura-view.fxml","Candidatura");
    }
    @FXML
    void onClickGuardar(ActionEvent actionEvent) {
        SceneNavegator.navigateToInjection("Candidatura-view.fxml","Candidatura");
    }
}