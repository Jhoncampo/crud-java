package Clases;

import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class CUsuarios {

    public void MostarSexoCombo(ComboBox<String> comboSexo){
        Clases.CConexion objetoConexion = new Clases.CConexion();

        comboSexo.getItems().clear();
        comboSexo.setValue("Seleccione Sexo:");
        String sql = "select * from sexo;";
        try{
            Statement st = objetoConexion.estableceConexion().createStatement();
            ResultSet rs = st.executeQuery(sql);

            while (rs.next()){
                int idSexo = rs.getInt("id");
                String nombreSexo = rs.getString("sexo");

                comboSexo.getItems().add(nombreSexo);
                comboSexo.getProperties().put(nombreSexo, idSexo);
            }
        }catch (Exception e){
            showAlert("ERROR", "Error al mostrar los sexos, error: "+ e.toString());
        } finally {
            objetoConexion.cerrarConexion();
        }
    }

    public void AgregarUsuario(  TextField nombres, TextField apellidos, ComboBox<String> combosexo, TextField edad, DatePicker fnacimiento, File foto){
        CConexion objetoConexion = new CConexion();
        String consulta = "INSERT INTO usuarios(nombres,apellidos,fksexo,edad,fnacimiento,foto) values(?,?,?,?,?,?)";

        try(FileInputStream fis = new FileInputStream(foto);
            CallableStatement cs = objetoConexion.estableceConexion().prepareCall(consulta)){

            cs.setString(1, nombres.getText());
            cs.setString(2, apellidos.getText());

            String nombreSexoSeleccionado = combosexo.getSelectionModel().getSelectedItem();
            int idSexo = (int) combosexo.getProperties().get(nombreSexoSeleccionado);

            cs.setInt(3, idSexo);

            cs.setInt(4, Integer.parseInt(edad.getText()));

            LocalDate fechaSeleccionada = fnacimiento.getValue();
            Date fechaSQL = Date.valueOf(fechaSeleccionada);
            cs.setDate(5, fechaSQL);

            cs.setBinaryStream(6, fis, (int) foto.length());

            cs.execute();

            showAlert("Información", "Se guardo correctamente");

        }catch (Exception e){
            showAlert("Información", "Error al guardar"+e.toString());
        }finally {
            objetoConexion.cerrarConexion();
        }
    }

    public void MostrarUsuarios(TableView<Object[]> TablaTotalUsuarios){
        Clases.CConexion objetoConexion = new Clases.CConexion();

        TableColumn<Object[], String> idColumn = new TableColumn<>("Id");
        TableColumn<Object[], String> nombresColumn = new TableColumn<>("Nombres");
        TableColumn<Object[], String> apellidosColumn = new TableColumn<>("Apellidos");
        TableColumn<Object[], String> sexoColumn = new TableColumn<>("Sexo");
        TableColumn<Object[], String> edadColumn = new TableColumn<>("Edad");
        TableColumn<Object[], String> fnacimientoColumn = new TableColumn<>("FNacimiento");
        TableColumn<Object[], String> fotoColumn = new TableColumn<>("Foto");


        idColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue()[0].toString()));
        nombresColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue()[1].toString()));
        apellidosColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue()[2].toString()));
        sexoColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue()[3].toString()));
        edadColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue()[4].toString()));
        fnacimientoColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue()[5].toString()));
        fotoColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue()[6].toString()));


        TablaTotalUsuarios.getColumns().addAll(idColumn,nombresColumn,apellidosColumn,sexoColumn,edadColumn, fnacimientoColumn,fotoColumn);

        String sql = "select u.id, u.nombres, u.apellidos, s.sexo, u.edad, u.fnacimiento, u.foto from usuarios u " +
                "inner join sexo s on u.fksexo = s.id order by u.id asc";

        try{
            Statement st = objetoConexion.estableceConexion().createStatement();
            ResultSet rs = st.executeQuery(sql);

            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");

            while (rs.next()){
                java.sql.Date fechaSQL = rs.getDate("fnacimiento");
                String nuevaFecha = (fechaSQL != null) ? sdf.format(fechaSQL): null;

                byte[] imageBytes = rs.getBytes("foto");
                Image foto = null;
                if(imageBytes != null){
                    try{
                        foto = new Image(new ByteArrayInputStream(imageBytes));

                    }catch (Exception e){
                        showAlert("ERROR", "ERROR: "+ e.toString());
                    }
                }
                Object[] rowData = {
                        rs.getString("id"),
                        rs.getString("nombres"),
                        rs.getString("apellidos"),
                        rs.getString("sexo"),
                        rs.getString("edad"),
                        nuevaFecha,
                        foto,

                };

                TablaTotalUsuarios.getItems().add(rowData);
            }



        }catch (Exception e){
            showAlert("ERROR", "Error al guardar: "+e.toString());
        }finally {
            objetoConexion.cerrarConexion();
        }

    }

    public void SeleccionarUsuario (TableView<Object[]> TablaTotalUsuarios, TextField id, TextField nombres, TextField apellidos, ComboBox<String> combosexo, TextField edad, DatePicker fnacimiento, ImageView vistaImagen, File foto){
        int fila = TablaTotalUsuarios.getSelectionModel().getSelectedIndex();
        if(fila >= 0){
            Object[] filaSeleccionada = TablaTotalUsuarios.getItems().get(fila);
            id.setText(filaSeleccionada[0].toString());
            nombres.setText(filaSeleccionada[1].toString());
            apellidos.setText(filaSeleccionada[2].toString());

            combosexo.getSelectionModel().select(filaSeleccionada[3].toString());

            edad.setText(filaSeleccionada[4].toString());

            String fechaString = filaSeleccionada[5].toString();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            LocalDate fechaLocalDate = LocalDate.parse(fechaString, formatter);

            fnacimiento.setValue(fechaLocalDate);

            Image imagen = (Image) filaSeleccionada[6];
            vistaImagen.setImage(imagen);

        }
    }

    public void ModificarUsuario(TextField id, TextField nombres, TextField apellidos, ComboBox<String> combosexo, TextField edad, DatePicker fnacimiento, File foto){
        CConexion objetoConexion = new CConexion();

        String consulta = "UPDATE usuarios SET nombres=?, apellidos=?, fksexo=?, edad=?, fnacimiento=?, foto=? WHERE id=?;";

        try{
            CallableStatement cs = objetoConexion.estableceConexion().prepareCall(consulta);

            cs.setString(1, nombres.getText());
            cs.setString(2, apellidos.getText());

            String nombreSexoSeleccionado = combosexo.getSelectionModel().getSelectedItem();
            int idSexo = (int) combosexo.getProperties().get(nombreSexoSeleccionado);
            cs.setInt(3, idSexo);

            cs.setInt(4, Integer.parseInt(edad.getText()));

            LocalDate fechaSeleccionada = fnacimiento.getValue();
            Date fechaSQL = Date.valueOf(fechaSeleccionada);
            cs.setDate(5, fechaSQL);

            if(foto != null){
                FileInputStream fis = new FileInputStream(foto);
                cs.setBinaryStream(6, fis, (int) foto.length());
            }else {
                String obtenerImagenActualSQL = "SELECT foto FROM usuarios WHERE id=?";
                try(PreparedStatement obtenerImagen = objetoConexion.estableceConexion().prepareCall(obtenerImagenActualSQL)){
                    obtenerImagen.setInt(1, Integer.parseInt(id.getText()));
                    ResultSet rs = obtenerImagen.executeQuery();

                    if (rs.next()){
                        Blob blob = rs.getBlob("foto");
                        if (blob != null){
                            cs.setBlob(6,blob);
                        }else{
                            cs.setNull(6, Types.BLOB);
                        }
                    }

                }
            }
            cs.setInt(7, Integer.parseInt(id.getText()));
            cs.execute();

            showAlert("Información", "Se modificó");



        }catch (Exception e){
            showAlert("Información", "No se modifcó: "+e.toString());
        }finally {
            objetoConexion.cerrarConexion();
        }
    }

    public void EliminarUsuario(TextField id){
        CConexion objetoConexion = new CConexion();
        String consulta = "DELETE FROM usuarios WHERE id=?;";
        try{
            CallableStatement cs = objetoConexion.estableceConexion().prepareCall(consulta);
            cs.setInt(1, Integer.parseInt(id.getText()));
            cs.execute();
            showAlert("Información", "Eliminado correctamente");
        }catch (Exception e){
            showAlert("ERROR", "ERROR: "+e.toString());
        }finally {
            objetoConexion.cerrarConexion();
        }


    }

    public void LimpiarCampos(TextField id, TextField nombres, TextField apellidos, ComboBox<String> combosexo, TextField edad, DatePicker fnacimiento, File foto){
        id.setText("");
        nombres.setText("");
        apellidos.setText("");

        edad.setText("");
        fnacimiento.setValue(LocalDate.now());

    }

    private void showAlert(String title, String content){
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setContentText(content);
        alert.showAndWait();
    }


}
