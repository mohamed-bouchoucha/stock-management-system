package com.example.newprojet;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import com.example.newprojet.User.Fournisseur;

public class FournisseurEditDialogController {

    @FXML
    private TextField txtCode;

    @FXML
    private TextField txtNom;

    @FXML
    private TextField txtAdresse;

    @FXML
    private TextField txtVille;

    @FXML
    private TextField txtPays;

    @FXML
    private TextField txtTelephone;

    @FXML
    private TextField txtEmail;

    @FXML
    private TextField txtSiteWeb;

    private Stage dialogStage;
    private Fournisseur fournisseur;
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

    public void setFournisseur(Fournisseur fournisseur) {
        this.fournisseur = fournisseur;

        txtCode.setText(fournisseur.getCode());
        txtNom.setText(fournisseur.getNom());
        txtAdresse.setText(fournisseur.getAdresse());
        txtTelephone.setText(fournisseur.getTelephone());
        txtEmail.setText(fournisseur.getEmail());

        // Si c'est un nouveau fournisseur, le code est modifiable, sinon non
        txtCode.setEditable(fournisseur.getCode() == null || fournisseur.getCode().isEmpty());
    }

    public boolean isOkClicked() {
        return okClicked;
    }

    @FXML
    private void handleOk() {
        if (isInputValid()) {
            fournisseur.setCode(txtCode.getText());
            fournisseur.setNom(txtNom.getText());
            fournisseur.setAdresse(txtAdresse.getText());
            fournisseur.setTelephone(txtTelephone.getText());
            fournisseur.setEmail(txtEmail.getText());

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
