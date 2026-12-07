package com.tracker.controllers;

import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

import com.tracker.business.ContactoService;
import com.tracker.business.EmpresaService;
import com.tracker.common.AppContext;
import com.tracker.common.ContextKeys;
import com.tracker.common.SceneNavegator;
import com.tracker.data.entity.Contacto;
import com.tracker.data.entity.Empresa;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;

public class EmpresaController implements Initializable {

    @FXML private Button btnAñadirContacto;
    @FXML private Button btnEliminarContacto;
    @FXML private BorderPane fondo3;
    @FXML private ListView<Contacto> listContacto;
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
    public void initialize(URL location, ResourceBundle resources) {
        contactoService = (ContactoService) AppContext.getInstance().get(ContextKeys.CONTACTO_SERVICE);
        if (contactoService == null) {
            contactoService = (ContactoService) AppContext.getInstance().get(ContextKeys.CONTACTO_SERVICE);
        }

        btnEliminarContacto.setDisable(true);
        configurarCeldasLista();

        if (AppContext.getInstance().get(ContextKeys.SELECCIONADO) != null) {
            setDatos(
                    (Empresa) AppContext.getInstance().get(ContextKeys.SELECCIONADO),
                    (EmpresaService) AppContext.getInstance().get(ContextKeys.EMPRESA_SERVICE)
            );

            if (empresaService != null && contactoService != null) {
                cargarcontactos(contactoService);
            }

            listContacto.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
                if (newValue != null) {
                    AppContext.getInstance().put(ContextKeys.CONTACTO_SELECIONADO, newValue);
                    btnEliminarContacto.setDisable(false);
                } else {
                    btnEliminarContacto.setDisable(true);
                }
            });

            fondo3.addEventFilter(MouseEvent.MOUSE_PRESSED, event -> {
                Node nodoPulsado = (Node) event.getTarget();
                boolean clicProtegido = false;

                while (nodoPulsado != null) {
                    // Si se hace clic en la lista o en el botón eliminar, no limpiamos la selección
                    if (nodoPulsado == listContacto || nodoPulsado == btnEliminarContacto) {
                        clicProtegido = true;
                        break;
                    }
                    nodoPulsado = nodoPulsado.getParent();
                }

                if (!clicProtegido) {
                    AppContext.getInstance().put(ContextKeys.CONTACTO_SELECIONADO, null);
                    listContacto.getSelectionModel().clearSelection();
                    btnEliminarContacto.setDisable(true);
                }
            });
        }
    }

    /**
     * Configura cómo se muestra cada objeto Contacto en el ListView sin perder su referencia real.
     */
    private void configurarCeldasLista() {
        DateTimeFormatter formatoFecha = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        listContacto.setCellFactory(param -> new ListCell<Contacto>() {
            @Override
            protected void updateItem(Contacto c, boolean empty) {
                super.updateItem(c, empty);
                if (empty || c == null) {
                    setText(null);
                } else {
                    String nombre = c.getNombre() != null ? c.getNombre() : "Sin nombre";
                    String puesto = (c.getPuesto() != null && !c.getPuesto().isBlank()) ? c.getPuesto() : "Sin puesto";
                    String email = (c.getEmail() != null && !c.getEmail().isBlank()) ? c.getEmail() : "Sin email";
                    String telefono = (c.getTelefono() != null && !c.getTelefono().isBlank()) ? c.getTelefono() : "Sin teléfono";
                    String empresaNombre = (c.getEmpresaActual() != null && c.getEmpresaActual().getNombre() != null)
                            ? c.getEmpresaActual().getNombre() : "Sin empresa";
                    String fecha = c.getFechaContacto() != null ? c.getFechaContacto().format(formatoFecha) : LocalDate.now().toString();

                    setText(String.format(
                            "Nombre: %s | Puesto: %s | Email: %s | Teléfono: %s | Empresa: %s | Fecha: %s",
                            nombre, puesto, email, telefono, empresaNombre, fecha
                    ));
                }
            }
        });
    }

    private void cargarcontactos(ContactoService contactoService) {
        listContacto.getItems().clear();
        List<Contacto> contactos = contactoService.listarPorEmpresa(empresa.getId());
        if (contactos != null) {
            listContacto.getItems().addAll(contactos);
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
        SceneNavegator.navigateToInjection("main-view.fxml", "Pagina Principal");
    }

    private void mostrarError(String titulo, String mensaje) {
        Alert error = new Alert(Alert.AlertType.ERROR);
        error.setTitle("Error");
        error.setHeaderText(titulo);
        error.setContentText(mensaje);
        error.showAndWait();
    }

    @FXML
    public void onClickEliminarContacto(ActionEvent actionEvent) {
        Contacto seleccionado = listContacto.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            seleccionado = (Contacto) AppContext.getInstance().get(ContextKeys.CONTACTO_SELECIONADO);
        }

        if (seleccionado != null) {
            try {
                contactoService.eliminar(seleccionado.getId());

                AppContext.getInstance().put(ContextKeys.CONTACTO_SELECIONADO, null);
                listContacto.getSelectionModel().clearSelection();
                btnEliminarContacto.setDisable(true);

                cargarcontactos(contactoService);
            } catch (Exception e) {
                mostrarError("Error al eliminar contacto", e.getMessage());
            }
        }
    }

    @FXML
    public void onClickAñadirContacto(ActionEvent actionEvent) {
        SceneNavegator.navigateToInjection("añadircontacto-view.fxml", "Añadir Contacto");
    }
}
