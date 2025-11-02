package com.example.newprojet;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import com.example.newprojet.User.LocalStockage;

public class LocalStockageEditDialogController {

    @FXML
    private TextField txtCode;

    @FXML
    private TextField txtNom;

    @FXML
    private ComboBox<String> cboType;

    @FXML
    private Spinner<Integer> spnCapacite;

    @FXML
    private TextField txtEmplacement;

    private Stage dialogStage;
    private LocalStockage localStockage;
    private boolean okClicked = false;

    @FXML
    private void initialize() {
        // Initialiser les types de local
        cboType.setItems(FXCollections.observableArrayList(
                "Entrepôt", "Magasin", "Armoire", "Étagère", "Autre"));

        // Configurer le spinner de capacité
        SpinnerValueFactory<Integer> valueFactory =
                new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 10000, 100);
        spnCapacite.setValueFactory(valueFactory);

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

    public void setLocalStockage(LocalStockage localStockage) {
        this.localStockage = localStockage;

        txtCode.setText(localStockage.getCode());
        txtNom.setText(localStockage.getNom());

        if (localStockage.getType() != null && !localStockage.getType().isEmpty()) {
            cboType.setValue(localStockage.getType());
        } else {
            cboType.getSelectionModel().selectFirst();
        }


        // Si c'est un nouveau local, le code est modifiable, sinon non
        txtCode.setEditable(localStockage.getCode() == null || localStockage.getCode().isEmpty());
    }

    public boolean isOkClicked() {
        return okClicked;
    }

    @FXML
    private void handleOk() {
        if (isInputValid()) {
            localStockage.setCode(txtCode.getText());
            localStockage.setNom(txtNom.getText());
            localStockage.setType(cboType.getValue());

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

        if (cboType.getValue() == null) {
            errorMessage += "Type non sélectionné!\n";
        }

        if (txtEmplacement.getText() == null || txtEmplacement.getText().isEmpty()) {
            errorMessage += "Emplacement invalide!\n";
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
