package com.yourcompany.leavesystem.controller;

import com.yourcompany.leavesystem.dao.EmployeeDAO;
import com.yourcompany.leavesystem.entity.Employee;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class LoginController {

    @FXML
    private TextField emailField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Label errorLabel;

    private EmployeeDAO employeeDAO;

    public LoginController() {
        this.employeeDAO = new EmployeeDAO();
    }

    @FXML
    private void handleLogin() {
        String email = emailField.getText();
        String password = passwordField.getText();

        if (email.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Email and password cannot be empty.");
            return;
        }

        Employee employee = employeeDAO.login(email, password);

        if (employee == null) {
            errorLabel.setText("Invalid email or password.");
        } else {
            // Get the current stage (window)
            Stage stage = (Stage) emailField.getScene().getWindow();

            if ("MANAGER".equals(employee.getRole())) {
                loadDashboard(stage, "ManagerDashboard.fxml", "Manager Dashboard", employee, 750, 550);
            } else if ("STAFF".equals(employee.getRole())) {
                loadDashboard(stage, "StaffDashboard.fxml", "Staff Dashboard", employee, 700, 550);
            }
        }
    }

    private void loadDashboard(Stage stage, String fxmlFile, String title, Employee user, int width, int height) {
        try {
            URL fxmlUrl = getClass().getClassLoader().getResource("fxml/" + fxmlFile);
            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();

            // Pass the logged-in user to the next controller
            if (user.getRole().equals("MANAGER")) {
                ManagerDashboardController controller = loader.getController();
                controller.initData(user);
            } else {
                StaffDashboardController controller = loader.getController();
                controller.initData(user);
            }

            Scene scene = new Scene(root, width, height);

            // --- THIS IS THE NEW PART ---
            // Apply the SAME stylesheet to the new scene
            scene.getStylesheets().add(getClass().getClassLoader().getResource("styles.css").toExternalForm());
            // --- END OF NEW PART ---

            stage.setScene(scene);
            stage.setTitle(title);
            stage.centerOnScreen();

        } catch (IOException e) {
            e.printStackTrace();
            errorLabel.setText("Error: Could not load dashboard.");
        }
    }

    // --- NEW METHOD FOR LOGOUT ---
    public static void loadLoginScreen(Stage stage) {
        try {
            URL fxmlUrl = LoginController.class.getClassLoader().getResource("fxml/LoginView.fxml");
            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();

            Scene scene = new Scene(root, 400, 350);
            // Apply the stylesheet
            scene.getStylesheets().add(LoginController.class.getClassLoader().getResource("styles.css").toExternalForm());

            stage.setScene(scene);
            stage.setTitle("Employee Leave System - Login");
            stage.centerOnScreen();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}