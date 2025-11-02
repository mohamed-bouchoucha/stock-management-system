package com.example.newprojet;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

import java.sql.*;
import java.util.Objects;

public class LoginController {

    public ImageView shieldIcon;
    public ImageView userIcon;
    public ImageView lockIcon;
    public ImageView checkIcon;
    public ImageView linkIcon;
    public ImageView arrowRightIcon;
    public ImageView errorIcon;
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;

    private Connection connection;

    public void initialize() {
        try {
            connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/gestion_stock_isimm", "root", "");;
        } catch (SQLException e) {
            errorLabel.setText("Erreur de connexion à la base");
        }
    }

    @FXML
    private void handleLogin(ActionEvent event) {
        String username = usernameField.getText();
        String password = passwordField.getText();

        try {
            PreparedStatement stmt = connection.prepareStatement("SELECT * FROM users WHERE username = ? AND password = ?");
            stmt.setString(1, username);
            stmt.setString(2, password); // À sécuriser avec un hash en production
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                // Login réussi
                Parent root = FXMLLoader.load(Objects.requireNonNull(getClass().getResource("/com/example/newprojet/DashboardView.fxml")));
                Stage stage = (Stage) usernameField.getScene().getWindow();
                stage.setScene(new Scene(root));
                stage.show();
            } else {
                errorLabel.setText("Identifiants incorrects !");
            }

        } catch (Exception e) {
            errorLabel.setText("Erreur de connexion");
        }
    }
}
