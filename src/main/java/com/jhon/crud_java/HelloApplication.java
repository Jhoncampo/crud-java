package com.jhon.crud_java;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource("FXPrincipal.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1270, 720);
        stage.setTitle("CRUD");
        stage.setScene(scene);
        stage.show();
    }
}

