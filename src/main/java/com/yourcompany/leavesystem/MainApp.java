package com.yourcompany.leavesystem;

import com.yourcompany.leavesystem.util.HibernateUtil;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        URL fxmlUrl = getClass().getClassLoader().getResource("fxml/LoginView.fxml");
        if (fxmlUrl == null) {
            System.err.println("Cannot find FXML file. Check the path.");
            return;
        }

        Parent root = FXMLLoader.load(fxmlUrl);
        Scene scene = new Scene(root, 400, 350);

        // --- THIS IS THE NEW LINE ---
        // It attaches your stylesheet to the login scene
        scene.getStylesheets().add(getClass().getClassLoader().getResource("styles.css").toExternalForm());
        // --- END OF NEW LINE ---

        primaryStage.setTitle("Employee Leave System - Login");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    @Override
    public void stop() {
        HibernateUtil.shutdown();
    }

    public static void main(String[] args) {
        launch(args);
    }
}