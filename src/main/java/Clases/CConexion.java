package Clases;


import javafx.scene.control.Alert;

import java.sql.Connection;
import java.sql.DriverManager;

public class CConexion {
    Connection conectar = null;

    String usuario = "root";
    String contrasena = "contrasena";
    String db = "busuarios";
    String ip = "localhost";
    String puerto = "3306";

    String cadena = "jdbc:mysql://"+ip+":"+puerto+"/"+db;

    public Connection estableceConexion(){
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            conectar = DriverManager.getConnection(cadena, usuario, contrasena);
            showAlert("Mensaje", "Se conectó a la base de datos");

        }catch (Exception e){
            showAlert("Mensaje", "No se conectó a la base de datos, error: "+e.toString());
        }
        return  conectar;
    }

    private void showAlert(String title, String content){
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setContentText(content);
        alert.showAndWait();
    }

    public void cerrarConexion(){
        try{
            if (conectar != null && !conectar.isClosed()){
                conectar.close();
                showAlert("Mensaje", "Conexión Cerrada");
            }
        }catch (Exception e){
            showAlert("Mensaje", "Error al cerrar conexión, error:"+ e.toString());
        }
    }
}
