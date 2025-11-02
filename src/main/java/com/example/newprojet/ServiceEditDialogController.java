package com.example.newprojet;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import com.example.newprojet.User.Service;

public class ServiceEditDialogController {

    @FXML
    private TextField txtCode;

    @FXML
    private TextField txtNom;

    @FXML
    private TextField txtResponsable;

    @FXML
    private TextField txtTelephone;

    @FXML
    private TextField txtEmail;

    @FXML
    private TextField txtLocalisation;

    private Stage dialogStage;
    private Service service;
    private boolean okClicked = false;

    @FXML
    private void initialize() {
        // Ajouter des validateurs
        txtCode.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue.length() > 10) {
                txtCode.setText(oldValue);
            }
        });
    }

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    public void setService(Service service) {
        this.service = service;

        txtCode.setText(service.getCode());
        txtNom.setText(service.getNom());
        txtResponsable.setText(service.getResponsable());
        // Si c'est un nouveau service, le code est modifiable, sinon non
        txtCode.setEditable(service.getCode() == null || service.getCode().isEmpty());
    }

    public boolean isOkClicked() {
        return okClicked;
    }

    @FXML
    private void handleOk() {
        if (isInputValid()) {
            service.setCode(txtCode.getText());
            service.setNom(txtNom.getText());
            service.setResponsable(txtResponsable.getText());

            okClicked = true;
            dialogStage.close();
        }
    }

    @FXML
    private void handleCancel() {
        dialogStage.close();
    }

    private boolean isInputValid() {
        String errorMessage = "";

        if (txtCode.getText() == null || txtCode.getText().isEmpty()) {
            errorMessage += "Code invalide!\n";
        }

        if (txtNom.getText() == null || txtNom.getText().isEmpty()) {
            errorMessage += "Nom invalide!\n";
        }

        if (txtResponsable.getText() == null || txtResponsable.getText().isEmpty()) {
            errorMessage += "Responsable invalide!\n";
        }

        if (errorMessage.isEmpty()) {
            return true;
        } else {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.initOwner(dialogStage);
            alert.setTitle("Champs invalides");
            alert.setHeaderText("Veuillez corriger les champs invalides");
            alert.setContentText(errorMessage);

            alert.showAndWait();

            return false;
        }
    }
}