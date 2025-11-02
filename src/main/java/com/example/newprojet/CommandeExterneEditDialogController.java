package com.example.newprojet;

import com.example.newprojet.DAO.FournisseurDAOImpl;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import com.example.newprojet.User.CommandeExterne;
import com.example.newprojet.User.Fournisseur;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class CommandeExterneEditDialogController {

    @FXML
    private TextField txtNumero;

    @FXML
    private DatePicker datePicker;

    @FXML
    private ComboBox<Fournisseur> cboFournisseur;

    @FXML
    private DatePicker dateLivraisonPicker;

    @FXML
    private TextArea txtCommentaire;

    private Stage dialogStage;
    private CommandeExterne commandeExterne;
    private FournisseurDAOImpl fournisseurDAO;
    private boolean okClicked = false;

    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML
    private void initialize() {
        // Configurer les DatePickers
        datePicker.setValue(LocalDate.now());
        dateLivraisonPicker.setValue(LocalDate.now().plusDays(7));

        // Configurer le convertisseur pour le ComboBox de fournisseurs
        cboFournisseur.setConverter(new StringConverter<Fournisseur>() {
            @Override
            public String toString(Fournisseur fournisseur) {
                return fournisseur == null ? null : fournisseur.getNom();
            }

            @Override
            public Fournisseur fromString(String string) {
                return null; // Non utilisé
            }
        });
    }

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    public void setCommandeExterne(CommandeExterne commandeExterne) {
        this.commandeExterne = commandeExterne;

        txtNumero.setText(commandeExterne.getNumero());
        datePicker.setValue(commandeExterne.getDateCommande());
        dateLivraisonPicker.setValue(commandeExterne.getDateLivraison());

        // Si c'est une nouvelle commande, le numéro est modifiable, sinon non
        txtNumero.setEditable(commandeExterne.getNumero() == null || commandeExterne.getNumero().isEmpty());
    }

    public void setFournisseurDAO(FournisseurDAOImpl fournisseurDAO) {
        this.fournisseurDAO = fournisseurDAO;

        // Charger les fournisseurs
        List<Fournisseur> fournisseurs = fournisseurDAO.findAll();
        cboFournisseur.setItems(FXCollections.observableArrayList(fournisseurs));

        // Sélectionner le fournisseur de la commande si disponible
        if (commandeExterne != null && commandeExterne.getFournisseur() != null) {
            for (Fournisseur fournisseur : fournisseurs) {
                if (fournisseur.getCode().equals(commandeExterne.getFournisseur().getCode())) {
                    cboFournisseur.getSelectionModel().select(fournisseur);
                    break;
                }
            }
        }
    }

    public boolean isOkClicked() {
        return okClicked;
    }

    @FXML
    private void handleOk() {
        if (isInputValid()) {
            commandeExterne.setNumero(txtNumero.getText());
            commandeExterne.setDateCommande(datePicker.getValue());
            commandeExterne.setFournisseur(cboFournisseur.getValue());
            commandeExterne.setDateLivraison(dateLivraisonPicker.getValue());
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

        if (txtNumero.getText() == null || txtNumero.getText().isEmpty()) {
            errorMessage += "Numéro invalide!\n";
        }

        if (datePicker.getValue() == null) {
            errorMessage += "Date invalide!\n";
        }

        if (cboFournisseur.getValue() == null) {
            errorMessage += "Fournisseur non sélectionné!\n";
        }

        if (dateLivraisonPicker.getValue() == null) {
            errorMessage += "Date de livraison prévue invalide!\n";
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