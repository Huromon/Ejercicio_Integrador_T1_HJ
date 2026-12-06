package com.tracker.controllers;

import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

import com.tracker.business.ContactoService;
import com.tracker.business.EmpresaService;
import com.tracker.business.EntrevistaService;
import com.tracker.common.AppContext;
import com.tracker.common.ContextKeys;
import com.tracker.common.SceneNavegator;
import com.tracker.data.entity.Contacto;
import com.tracker.data.entity.Empresa;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class EmpresaController implements Initializable {
    @FXML
    private ListView<String> listContacto;
    @FXML private Label txtID;
    @FXML private Label txtNombre;
    @FXML private Label txtSector;
    @FXML private Label txtWeb;
    @FXML private Label txtFechaRegistro;

    @FXML private Button btnVolver;
    @FXML private Button btnEliminar;

    private Empresa empresa;
    private EmpresaService empresaService;
    private ContactoService contactoService;

    @Override
    public void initialize(URL location, ResourceBundle resources){



        if (AppContext.getInstance().get(ContextKeys.SELECCIONADO) != null) {
            setDatos(
                    (Empresa) AppContext.getInstance().get(ContextKeys.SELECCIONADO),
                    (EmpresaService) AppContext.getInstance().get(ContextKeys.EMPRESA_SERVICE)
            );
            ContactoService contactoService = (ContactoService) AppContext.getInstance().get(ContextKeys.CONTACTO_SERVICE);
            if (empresaService != null && contactoService != null) {
                List<Contacto> contactos = contactoService.listarPorEmpresa(empresa.getId());
                for (Contacto contacto : contactos) {
                    String linea =
                            contacto.getNombre() + " / " +
                            contacto.getPuesto() + " / "+
                            contacto.getEmail() + " / "+
                            contacto.getTelefono()+" / "+
                            contacto.getFechaContacto();
                    listContacto.getItems().add(linea);
                }
                }



        }
    }

    public void setDatos(Empresa empresa, EmpresaService empresaService) {
        this.empresa = empresa;
        this.empresaService = empresaService;
        cargarDatosEnVista();
    }

    private void cargarDatosEnVista() {
        if (empresa != null) {
            txtID.setText(String.valueOf(empresa.getId()));
            txtNombre.setText(empresa.getNombre());

            txtSector.setText(empresa.getSector() != null && !empresa.getSector().isBlank()
                    ? empresa.getSector() : "No especificado");

            txtWeb.setText(empresa.getWeb() != null && !empresa.getWeb().isBlank()
                    ? empresa.getWeb() : "No especificada");

            if (empresa.getFechaRegistro() != null) {
                DateTimeFormatter formato = DateTimeFormatter.ofPattern("dd/MM/yyyy");
                txtFechaRegistro.setText(empresa.getFechaRegistro().format(formato));
            } else {
                txtFechaRegistro.setText("-");
            }
        }
    }

    @FXML
    void onClickVolver(ActionEvent event) {
        cerrarVentana();
    }

    @FXML
    void onClickEliminar(ActionEvent event) {
        if (empresa == null) return;

        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION);
        alerta.setTitle("Confirmar eliminación");
        alerta.setHeaderText("¿Eliminar la empresa " + empresa.getNombre() + "?");
        alerta.setContentText("Esta acción no se puede deshacer.");

        Optional<ButtonType> resultado = alerta.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                empresaService.eliminar(empresa.getId());
                cerrarVentana();
            } catch (Exception e) {
                mostrarError("Error al eliminar", e.getMessage());
            }
        }
    }

    private void cerrarVentana() {
        SceneNavegator.navigateToInjection("main-view.fxml","Pagina Principal");
    }

    private void mostrarError(String titulo, String mensaje) {
        Alert error = new Alert(Alert.AlertType.ERROR);
        error.setTitle("Error");
        error.setHeaderText(titulo);
        error.setContentText(mensaje);
        error.showAndWait();
    }
}
