package com.tracker.controllers;

import com.tracker.business.EntrevistaService;
import com.tracker.common.AppContext;
import com.tracker.common.ContextKeys;
import com.tracker.common.SceneNavegator;
import com.tracker.data.entity.Oferta;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;

import java.net.URL;
import java.time.LocalDate;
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
    private EntrevistaService entrevistaService;

    @Override
    public void initialize(URL location, ResourceBundle resources){
        entrevistaService = (EntrevistaService) AppContext.getInstance().get(ContextKeys.ENTREVISTA_SERVICE) ;
    btnGuardar.setDisable(true);
    inpResultado.textProperty().addListener((observable, oldValue, newValue) -> {
        comprobar();
    });
    inpTipo.textProperty().addListener((observable, oldValue, newValue) -> {
        comprobar();
    });

    }
    private void comprobar(){
        String resultado = inpResultado.getText();
        String tipo = inpTipo.getText();
        if(resultado.isEmpty() || tipo.isEmpty()){
            btnGuardar.setDisable(true);
        }else{
            btnGuardar.setDisable(false);
        }
    }

    @FXML
    void onClickCancelar(ActionEvent event) {

        SceneNavegator.navigateToInjection("Candidatura-view.fxml","Candidatura");
    }
    @FXML
    void onClickGuardar(ActionEvent actionEvent) {
        LocalDate fecha = dateFecha.getValue();
        if(fecha == null){
            fecha = LocalDate.now();
        }
        Oferta  oferta = (Oferta) AppContext.getInstance().get(ContextKeys.SELECCIONADO);
        entrevistaService.registrar(
                oferta.getId(),
                fecha,
                inpTipo.getText(),
                null,
                inpResultado.getText()


        );
        SceneNavegator.navigateToInjection("Candidatura-view.fxml","Candidatura");
    }
}