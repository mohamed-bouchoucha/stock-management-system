package com.example.newprojet;

import com.example.newprojet.DAO.ArticleDAOImpl;
import com.example.newprojet.DAO.LigneCommandeInterneDAOImpl;
import com.example.newprojet.DAO.LocalStockageDAOImpl;
import com.example.newprojet.User.LocalStockage;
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
import com.example.newprojet.User.CommandeInterne;
import com.example.newprojet.User.LigneCommandeInterne;

import java.io.IOException;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Optional;


public class CommandeInterneDetailsDialogController {

    @FXML public Label lbllocal;
    @FXML
    private Label lblNumero;

    @FXML
    private Label lblDate;

    @FXML
    private Label lblService;

    @FXML
    private Label lblEtat;

    @FXML
    private TextArea txtCommentaire;

    @FXML
    private TableView<LigneCommandeInterne> tableLignes;

    @FXML
    private TableColumn<LigneCommandeInterne, String> colArticleCode;

    @FXML
    private TableColumn<LigneCommandeInterne, String> colArticleNom;

    @FXML
    private TableColumn<LigneCommandeInterne, Integer> colQuantite;

    @FXML
    private TableColumn<LigneCommandeInterne, Double> colPrixUnitaire;

    @FXML
    private TableColumn<LigneCommandeInterne, Double> colTotal;

    @FXML
    private Label lblTotal;

    private Stage dialogStage;
    private CommandeInterne commandeInterne;
    private LigneCommandeInterneDAOImpl ligneDAO;
    private ArticleDAOImpl articleDAO;
    private final ObservableList<LigneCommandeInterne> lignesData = FXCollections.observableArrayList();
    private LocalStockageDAOImpl localStockageDAO;

    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML
    private void initialize() {
        // Initialiser les DAOs
        ligneDAO = new LigneCommandeInterneDAOImpl();
        articleDAO = new ArticleDAOImpl();

        // Configurer les colonnes de la table
        colArticleCode.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getArticle().getReference()));
        colArticleNom.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getArticle().getDesignation()));
        colQuantite.setCellValueFactory(cellData ->
                new SimpleIntegerProperty(cellData.getValue().getQuantite()).asObject());
        colTotal.setCellValueFactory(cellData ->
                new SimpleDoubleProperty(cellData.getValue().getQuantite() * cellData.getValue().getPrixUnitaire()).asObject());

        // Formater les colonnes de prix
        colPrixUnitaire.setCellFactory(tc -> new TableCell<LigneCommandeInterne, Double>() {
            @Override
            protected void updateItem(Double price, boolean empty) {
                super.updateItem(price, empty);
                if (empty) {
                    setText(null);
                } else {
                    setItem((price));
                }
            }
        });

        colTotal.setCellFactory(tc -> new TableCell<LigneCommandeInterne, Double>() {
            @Override
            protected void updateItem(Double price, boolean empty) {
                super.updateItem(price, empty);
                if (empty) {
                    setText(null);
                } else {
                    setItem((price));
                }
            }
        });
        localStockageDAO = new LocalStockageDAOImpl();
    }

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    public void setCommandeInterne(CommandeInterne commandeInterne) {
        this.commandeInterne = commandeInterne;

        // Afficher les informations de la commande
        lblNumero.setText(commandeInterne.getNumero());
        lblDate.setText(commandeInterne.getDateCommande() != null ? dateFormatter.format(commandeInterne.getDateCommande()) : "");
        lblService.setText(commandeInterne.getService() != null ? commandeInterne.getService().getNom() : "");
        lblEtat.setText(commandeInterne.getEtat());
        if(commandeInterne.getCodeLocal() != null && !commandeInterne.getCodeLocal().isEmpty()) {
            LocalStockage local = localStockageDAO.findById(commandeInterne.getCodeLocal());
            lbllocal.setText(local != null ? local.getNom() : "Local non trouvé");
        } else {
            lbllocal.setText("Aucun local associé");
        }
        // Charger les lignes de commande
        loadLignesCommande();
    }

    private void loadLignesCommande() {
        lignesData.clear();
        List<LigneCommandeInterne> lignes = ligneDAO.findByCommande(commandeInterne);
        lignesData.addAll(lignes);
        tableLignes.setItems(lignesData);

        // Calculer le total
        updateTotal();
    }

    private void updateTotal() {
        double total = 0;
        for (LigneCommandeInterne ligne : lignesData) {
            total += ligne.getQuantite() * ligne.getArticle().getPrixUnitaire();
        }
        lblTotal.setText(String.valueOf((total)));
    }

    @FXML
    private void handleAddArticle() {
        if (!"EN_ATTENTE".equals(commandeInterne.getEtat())) {
            showAlert(Alert.AlertType.WARNING, "Action impossible",
                    "Ajout impossible", "Seules les commandes en attente peuvent être modifiées.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(getClass().getResource("/com/example/newprojet/LigneCommandeInterneDialog.fxml"));
            Parent page = loader.load();

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Ajouter un Article");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(this.dialogStage);
            Scene scene = new Scene(page);
            dialogStage.setScene(scene);

            LigneCommandeInterneDialogController controller = loader.getController();
            controller.setDialogStage(dialogStage);
            controller.setCommandeInterne(commandeInterne);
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
        if (!"EN_ATTENTE".equals(commandeInterne.getEtat())) {
            showAlert(Alert.AlertType.WARNING, "Action impossible",
                    "Suppression impossible", "Seules les commandes en attente peuvent être modifiées.");
            return;
        }

        LigneCommandeInterne selectedLigne = tableLignes.getSelectionModel().getSelectedItem();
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