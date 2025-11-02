package com.example.newprojet;

import com.example.newprojet.DAO.ArticleDAOImpl;
import com.example.newprojet.DAO.LigneCommandeExterneDAOImpl;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import com.example.newprojet.User.CommandeExterne;
import com.example.newprojet.User.LigneCommandeExterne;

import java.io.IOException;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class CommandeExterneDetailsDialogController {

    @FXML
    private Label lblNumero;

    @FXML
    private Label lblDate;

    @FXML
    private Label lblFournisseur;

    @FXML
    private Label lblEtat;

    @FXML
    private Label lblDateLivraison;

    @FXML
    private TextArea txtCommentaire;

    @FXML
    private TableView<LigneCommandeExterne> tableLignes;

    @FXML
    private TableColumn<LigneCommandeExterne, String> colArticleCode;

    @FXML
    private TableColumn<LigneCommandeExterne, String> colArticleNom;

    @FXML
    private TableColumn<LigneCommandeExterne, Integer> colQuantite;

    @FXML
    private TableColumn<LigneCommandeExterne, Double> colPrixUnitaire;

    @FXML
    private TableColumn<LigneCommandeExterne, Double> colTotal;

    @FXML
    private Label lblTotal;

    private Stage dialogStage;
    private CommandeExterne commandeExterne;
    private LigneCommandeExterneDAOImpl ligneDAO;
    private ArticleDAOImpl articleDAO;
    private ObservableList<LigneCommandeExterne> lignesData = FXCollections.observableArrayList();

    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final NumberFormat currencyFormatter = NumberFormat.getCurrencyInstance(Locale.FRANCE);

    @FXML
    private void initialize() {
        // Initialiser les DAOs
        ligneDAO = new LigneCommandeExterneDAOImpl();
        articleDAO = new ArticleDAOImpl();

        // Configurer les colonnes de la table
        colArticleCode.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getArticle().getReference()));
        colArticleNom.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getArticle().getDesignation()));
        colQuantite.setCellValueFactory(cellData ->
                new SimpleIntegerProperty(cellData.getValue().getQuantite()).asObject());
        colPrixUnitaire.setCellValueFactory(cellData ->
                new SimpleDoubleProperty(cellData.getValue().getPrixUnitaire()).asObject());
        colTotal.setCellValueFactory(cellData ->
                new SimpleDoubleProperty(cellData.getValue().getQuantite() * cellData.getValue().getPrixUnitaire()).asObject());

        // Formater les colonnes de prix
        colPrixUnitaire.setCellFactory(tc -> new TableCell<LigneCommandeExterne, Double>() {
            @Override
            protected void updateItem(Double price, boolean empty) {
                super.updateItem(price, empty);
                if (empty) {
                    setText(null);
                } else {
                    setText(currencyFormatter.format(price));
                }
            }
        });

        colTotal.setCellFactory(tc -> new TableCell<LigneCommandeExterne, Double>() {
            @Override
            protected void updateItem(Double price, boolean empty) {
                super.updateItem(price, empty);
                if (empty) {
                    setText(null);
                } else {
                    setText(currencyFormatter.format(price));
                }
            }
        });
    }

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    public void setCommandeExterne(CommandeExterne commandeExterne) {
        this.commandeExterne = commandeExterne;

        // Afficher les informations de la commande
        lblNumero.setText(commandeExterne.getNumero());
        lblDate.setText(commandeExterne.getDateCommande() != null ? dateFormatter.format(commandeExterne.getDateCommande()) : "");
        lblFournisseur.setText(commandeExterne.getFournisseur() != null ? commandeExterne.getFournisseur().getNom() : "");
        lblEtat.setText(commandeExterne.getEtat());
        lblDateLivraison.setText(commandeExterne.getDateLivraison() != null ?
                dateFormatter.format(commandeExterne.getDateLivraison()) : "");

        // Charger les lignes de commande
        loadLignesCommande();
    }

    private void loadLignesCommande() {
        lignesData.clear();
        List<LigneCommandeExterne> lignes = ligneDAO.findByCommande(commandeExterne);
        lignesData.addAll(lignes);
        tableLignes.setItems(lignesData);

        // Calculer le total
        updateTotal();
    }

    private void updateTotal() {
        double total = 0;
        for (LigneCommandeExterne ligne : lignesData) {
            total += ligne.getQuantite() * ligne.getPrixUnitaire();
        }
        lblTotal.setText(currencyFormatter.format(total));
    }

    @FXML
    private void handleAddArticle() {
        if (!"EN_ATTENTE".equals(commandeExterne.getEtat())) {
            showAlert(Alert.AlertType.WARNING, "Action impossible",
                    "Ajout impossible", "Seules les commandes en attente peuvent être modifiées.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(getClass().getResource("/com/example/newprojet/LigneCommandeExterneDialog.fxml"));
            Parent page = loader.load();

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Ajouter un Article");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(this.dialogStage);
            Scene scene = new Scene(page);
            dialogStage.setScene(scene);

            LigneCommandeExterneDialogController controller = loader.getController();
            controller.setDialogStage(dialogStage);
            controller.setCommandeExterne(commandeExterne);
            controller.setArticleDAO(articleDAO);

            dialogStage.showAndWait();

            if (controller.isOkClicked()) {
                loadLignesCommande();
            }
        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Erreur",
                    "Erreur lors de l'ouverture de la fenêtre", e.getMessage());
        }
    }

    @FXML
    private void handleRemoveArticle() {
        if (!"EN_ATTENTE".equals(commandeExterne.getEtat())) {
            showAlert(Alert.AlertType.WARNING, "Action impossible",
                    "Suppression impossible", "Seules les commandes en attente peuvent être modifiées.");
            return;
        }

        LigneCommandeExterne selectedLigne = tableLignes.getSelectionModel().getSelectedItem();
        if (selectedLigne != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirmation de suppression");
            alert.setHeaderText("Supprimer l'article " + selectedLigne.getArticle().getDesignation());
            alert.setContentText("Êtes-vous sûr de vouloir supprimer cet article de la commande ?");

            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                ligneDAO.delete(selectedLigne);
                loadLignesCommande();
            }
        } else {
            showAlert(Alert.AlertType.WARNING, "Aucune sélection",
                    "Aucun article sélectionné", "Veuillez sélectionner un article dans la table.");
        }
    }

    @FXML
    private void handleClose() {
        dialogStage.close();
    }

    private void showAlert(Alert.AlertType type, String title, String header, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }
}