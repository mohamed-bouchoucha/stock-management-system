package com.example.newprojet;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.TextArea;
import javafx.stage.Stage;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.net.URL;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            // Get the FXML resource URL
            URL fxmlUrl = getClass().getResource("/com/example/newprojet/LoginView.fxml");
            if (fxmlUrl == null) {
                throw new IOException("Cannot find LoginView.fxml");
            }

            System.out.println("Loading FXML from: " + fxmlUrl);

            // Create the FXMLLoader with detailed error reporting
            FXMLLoader loader = new FXMLLoader(fxmlUrl);

            // Load the FXML
            Parent root = loader.load();
            System.out.println("FXML loaded successfully");

            // Get the controller
            Object controller = loader.getController();
            System.out.println("Controller: " + (controller != null ? controller.getClass().getName() : "null"));

            // Set up the scene
            Scene scene = new Scene(root);

            // Add CSS if available
            URL cssURL = getClass().getResource("/com/example/newprojet/style.css");
            if (cssURL != null) {
                scene.getStylesheets().add(cssURL.toExternalForm());
                System.out.println("CSS loaded successfully");
            } else {
                System.out.println("Warning: CSS file not found");
            }

            // Configure the stage
            primaryStage.setTitle("Gestion de Stock");
            primaryStage.setScene(scene);
            primaryStage.show();

        } catch (Exception e) {
            showDetailedErrorDialog(e);
        }
    }

    private void showDetailedErrorDialog(Exception e) {
        e.printStackTrace();

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Application Error");
        alert.setHeaderText("Failed to start application");
        alert.setContentText("Error: " + e.getMessage());

        // Create expandable Exception.
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        e.printStackTrace(pw);
        String exceptionText = sw.toString();

        TextArea textArea = new TextArea(exceptionText);
        textArea.setEditable(false);
        textArea.setWrapText(true);
        textArea.setMaxWidth(Double.MAX_VALUE);
        textArea.setMaxHeight(Double.MAX_VALUE);

        alert.getDialogPane().setExpandableContent(textArea);
        alert.getDialogPane().setExpanded(true);

        alert.showAndWait();
        Platform.exit();
    }

    public static void main(String[] args) {
        launch(args);
    }
}