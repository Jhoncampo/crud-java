package com.jhon.crud_java;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.stage.FileChooser;

import java.io.File;
import java.net.URL;
import java.util.ResourceBundle;

public class FXPrincipalController implements Initializable {

    @FXML
    private ComboBox<String> cbsexo = new ComboBox<>();
    private File selectedfile;
    @FXML
    private TextField txtnombreImagen;
    @FXML
    private ImageView vistaImagen;

    @FXML
    private TextField txtNombres;
    @FXML
    private TextField txtApellidos;
    @FXML
    private TextField txtEdad;
    @FXML
    private DatePicker datenacimiento;

    @FXML
    private TableView<Object[]> tbUsuarios;
    @FXML
    private TextField txtid;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        Clases.CUsuarios objetoUsuarios = new Clases.CUsuarios();
        objetoUsuarios.MostarSexoCombo(cbsexo);
        objetoUsuarios.MostrarUsuarios(tbUsuarios);

        txtid.setDisable(true);
        txtnombreImagen.setDisable(true);
    }

    @FXML
    private void openFileChooser(ActionEvent event){
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Seleccionar Imagen");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.gif")
        );
        selectedfile = fileChooser.showOpenDialog(null);

        if(selectedfile != null){
            System.out.println(selectedfile.toString());
            txtnombreImagen.setText("Imagen Seleccionada: "+ selectedfile.getName());

            try{
                Image image =  new Image(selectedfile.toURI().toString());
                vistaImagen.setImage(image);
            }catch (Exception e){
                txtnombreImagen.setText("Error al cargar imagen");
            }

        }else {
            txtnombreImagen.setText("Error de selección");
        }
    }

    @FXML
    private void guardarUsuario(ActionEvent event){
        Clases.CUsuarios objetoUsuarios = new Clases.CUsuarios();
        objetoUsuarios.AgregarUsuario( txtNombres, txtApellidos, cbsexo, txtEdad, datenacimiento, selectedfile);
        tbUsuarios.getColumns().clear();
        tbUsuarios.getItems().clear();
        objetoUsuarios.MostrarUsuarios(tbUsuarios);
        objetoUsuarios.LimpiarCampos(txtid, txtNombres, txtApellidos, cbsexo, txtEdad, datenacimiento, selectedfile);

    }

    @FXML
    private void seleccionarUsuario(MouseEvent event){
        Clases.CUsuarios objetoUsuarios = new Clases.CUsuarios();
        objetoUsuarios.SeleccionarUsuario(tbUsuarios, txtid, txtNombres, txtApellidos, cbsexo, txtEdad, datenacimiento, vistaImagen, selectedfile);

    }

    @FXML
    private void modificarUsuario(ActionEvent event){
        Clases.CUsuarios objetoUsuarios = new Clases.CUsuarios();
        objetoUsuarios.ModificarUsuario(txtid, txtNombres, txtApellidos, cbsexo, txtEdad, datenacimiento, selectedfile);

        tbUsuarios.getColumns().clear();
        tbUsuarios.getItems().clear();
        objetoUsuarios.MostrarUsuarios(tbUsuarios);
        objetoUsuarios.LimpiarCampos(txtid, txtNombres, txtApellidos, cbsexo, txtEdad, datenacimiento, selectedfile);

    }

    @FXML
    private void eliminarUsuario(ActionEvent event){
        Clases.CUsuarios objetoUsuarios = new Clases.CUsuarios();
        objetoUsuarios.EliminarUsuario(txtid);

        tbUsuarios.getItems().clear();
        tbUsuarios.getColumns().clear();
        objetoUsuarios.MostrarUsuarios(tbUsuarios);
        objetoUsuarios.LimpiarCampos(txtid, txtNombres, txtApellidos, cbsexo, txtEdad, datenacimiento, selectedfile);
    }
}
