package com.example.newprojet;

import com.example.newprojet.DAO.ArticleDAOImpl;
import com.example.newprojet.User.Article;
import com.example.newprojet.User.MouvementStock;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ArticleController {
    @FXML
    private ComboBox<String> cboTypeMouvement;
    @FXML
    private TextField txtQuantiteMouvement;
    @FXML
    private TextField txtMotifMouvement;
    @FXML
    private DatePicker dateMouvement;
    @FXML private TableView<Article> tableArticles;
    @FXML private TableColumn<Article, String> colReference, colDesignation, colCategorie;
    @FXML private TableColumn<Article, Double> colPrix;
    @FXML private TableColumn<Article, Integer> colQuantite, colStockMin;
    @FXML private TableColumn<Article, LocalDate> colDatePeremption;

    @FXML private TableView<MouvementStock> tableMouvements;
    @FXML private TableColumn<MouvementStock, String> colTypeMvt, colMotif, colUtilisateur;
    @FXML private TableColumn<MouvementStock, Integer> colQuantiteMvt;
    @FXML private TableColumn<MouvementStock, LocalDate> colDate;

    @FXML private TextField txtReference, txtDesignation, txtPrix, txtQuantite, txtStockMin, txtRecherche;
    @FXML private ComboBox<String> cboCategorie;
    @FXML private CheckBox chkConsommable, chkCritique;
    @FXML private DatePicker datePeremption;

    private ArticleDAOImpl articleDAO;
    private final ObservableList<Article> articlesData = FXCollections.observableArrayList();
    private final ObservableList<MouvementStock> mouvementsData = FXCollections.observableArrayList();

    public void initialize() {
        articleDAO = new ArticleDAOImpl();
        setupTableColumns();
        setupPlaceholders();
        setupTextFields();
        loadCategories();
        refreshArticlesTable();
        // Listen for selection in the articles table
        tableArticles.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> showArticleDetails(newSelection));
    }

    private void setupTableColumns() {
        // Articles table columns
        colReference.setCellValueFactory(new PropertyValueFactory<>("reference"));
        colDesignation.setCellValueFactory(new PropertyValueFactory<>("designation"));
        colCategorie.setCellValueFactory(new PropertyValueFactory<>("categorie"));
        colPrix.setCellValueFactory(new PropertyValueFactory<>("prix"));
        colQuantite.setCellValueFactory(new PropertyValueFactory<>("quantiteStock"));
        colStockMin.setCellValueFactory(new PropertyValueFactory<>("stockMinimal"));
        colDatePeremption.setCellValueFactory(new PropertyValueFactory<>("datePeremption"));

        // Center some columns
        colPrix.setStyle("-fx-alignment: CENTER-RIGHT;");
        colQuantite.setStyle("-fx-alignment: CENTER;");
        colStockMin.setStyle("-fx-alignment: CENTER;");

        colDatePeremption.setCellFactory(column -> new TableCell<Article, LocalDate>() {
            @Override
            protected void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setText(empty || date == null ? "" : date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
            }
        });

        // Mouvements table columns
        colTypeMvt.setCellValueFactory(new PropertyValueFactory<>("type"));
        colQuantiteMvt.setCellValueFactory(new PropertyValueFactory<>("quantite"));
        colMotif.setCellValueFactory(new PropertyValueFactory<>("motif"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("date"));
        colUtilisateur.setCellValueFactory(new PropertyValueFactory<>("utilisateur"));
    }

    private void setupPlaceholders() {
        txtReference.setPromptText("Référence...");
        txtDesignation.setPromptText("Désignation...");
        txtPrix.setPromptText("Prix (dt)");
        txtQuantite.setPromptText("Quantité...");
        txtStockMin.setPromptText("Stock minimal...");
        txtRecherche.setPromptText("Rechercher catégorie...");
    }

    private void setupTextFields() {
        setNumericOnly(txtPrix);
        setNumericOnly(txtQuantite);
        setNumericOnly(txtStockMin);
        colMotif.setCellValueFactory(new PropertyValueFactory<>("motif"));
    }

    private void setNumericOnly(TextField textField) {
        textField.textProperty().addListener((obs, oldValue, newValue) -> {
            if (!newValue.matches("\\d*(\\.\\d*)?")) {
                textField.setText(oldValue);
            }
        });
    }

    private void loadCategories() {
        cboCategorie.getItems().addAll("Informatique", "Fourniture", "Mobilier", "Laboratoire", "Autre");
    }

    public void refreshArticlesTable() {
        articlesData.clear();
        articlesData.addAll(articleDAO.findAll());
        tableArticles.setItems(articlesData);
    }

    public void showArticleDetails(Article article) {
        if (article != null) {
            txtReference.setText(article.getReference());
            txtDesignation.setText(article.getDesignation());
            cboCategorie.setValue(article.getCategorie());
            chkConsommable.setSelected(article.isConsommable());
            txtPrix.setText(String.valueOf(article.getPrix()));
            txtQuantite.setText(String.valueOf(article.getQuantiteStock()));
            txtStockMin.setText(String.valueOf(article.getStockMinimal()));
            datePeremption.setValue(article.getDatePeremption());
            chkCritique.setSelected(article.isCritique());
            initTableMouvements(article);
        } else {
            clearFields();
        }
    }

    public void initTableMouvements(Article article) {
        mouvementsData.clear();
        if (article != null && article.getMouvements() != null) {
            mouvementsData.addAll(article.getMouvements());
        }
        tableMouvements.setItems(mouvementsData);
    }

    public void clearFields() {
        txtReference.clear();
        txtDesignation.clear();
        cboCategorie.setValue(null);
        chkConsommable.setSelected(false);
        txtPrix.clear();
        txtQuantite.clear();
        txtStockMin.clear();
        datePeremption.setValue(null);
        chkCritique.setSelected(false);
    }

    @FXML
    public void handleNouveau(ActionEvent event) {
        clearFields();
        txtReference.setEditable(true);
        txtReference.requestFocus();
    }

    @FXML
    public void handleEnregistrer(ActionEvent event) {
        if (isValidInput()) {
            Article article = new Article();
            article.setReference(txtReference.getText());
            article.setDesignation(txtDesignation.getText());
            article.setCategorie(cboCategorie.getValue());
            article.setConsommable(chkConsommable.isSelected());
            article.setPrix(Double.parseDouble(txtPrix.getText()));
            article.setQuantiteStock(Integer.parseInt(txtQuantite.getText()));
            article.setStockMinimal(Integer.parseInt(txtStockMin.getText()));
            article.setDatePeremption(datePeremption.getValue());
            article.setCritique(chkCritique.isSelected());

            Article existing = articleDAO.findById(article.getReference());
            if (existing == null) {
                articleDAO.create(article);
                showSuccess("Création réussie", "Article créé avec succès !");
            } else {
                articleDAO.update(article);
                showSuccess("Mise à jour réussie", "Article mis à jour !");
            }

            refreshArticlesTable();
            clearFields();
        }
    }

    private boolean isValidInput() {
        if (txtReference.getText().isEmpty() || txtDesignation.getText().isEmpty() || cboCategorie.getValue() == null) {
            showError("Champs obligatoires", "Veuillez remplir tous les champs !");
            return false;
        }
        try {
            Double.parseDouble(txtPrix.getText());
            Integer.parseInt(txtQuantite.getText());
            Integer.parseInt(txtStockMin.getText());
        } catch (NumberFormatException e) {
            showError("Format invalide", "Prix, Quantité et Stock doivent être numériques !");
            return false;
        }
        return true;
    }

    @FXML
    public void handleSupprimer(ActionEvent event) {
        Article selected = tableArticles.getSelectionModel().getSelectedItem();
        if (selected != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirmation");
            alert.setHeaderText("Supprimer l'article");
            alert.setContentText("Êtes-vous sûr de vouloir supprimer l'article ?");
            if (alert.showAndWait().get() == ButtonType.OK) {
                articleDAO.delete(selected);
                refreshArticlesTable();
                showSuccess("Suppression réussie", "Article supprimé !");
            }
        }
    }

    @FXML
    public void handleAffecterLocal(ActionEvent event) {
        Article selected = tableArticles.getSelectionModel().getSelectedItem();
        if (selected != null) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("AffecterLocal.fxml"));
                Parent root = loader.load();
                AffecterLocalDialogController controller = loader.getController();
                controller.setArticle(selected);

                Stage stage = new Stage();
                stage.setTitle("Affecter un Local");
                stage.initModality(Modality.APPLICATION_MODAL);
                stage.setScene(new Scene(root));
                stage.showAndWait();
            } catch (IOException e) {
                e.printStackTrace();
                showError("Erreur", "Erreur lors de l'ouverture de la fenêtre de local.");
            }
        }
    }

    @FXML
    public void handleRechercher(ActionEvent event) {
        String category = txtRecherche.getText().toLowerCase();
        ObservableList<Article> filteredList = FXCollections.observableArrayList();
        for (Article article : articlesData) {
            if (article.getCategorie().toLowerCase().contains(category)) {
                filteredList.add(article);
            }
        }
        tableArticles.setItems(filteredList);
    }

    private void showSuccess(String title, String message) {
        showAlert(Alert.AlertType.INFORMATION, title, message);
    }

    private void showError(String title, String message) {
        showAlert(Alert.AlertType.ERROR, title, message);
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Méthodes pour les mouvements de stock
    public void handleEntreeStock(ActionEvent actionEvent) {
        cboTypeMouvement.setValue("Entrée");
        txtQuantiteMouvement.requestFocus();
    }

    public void handleSortieStock(ActionEvent actionEvent) {
        cboTypeMouvement.setValue("Sortie");
        txtQuantiteMouvement.requestFocus();
    }

    public void handleNouveauMouvement(ActionEvent actionEvent) {
        cboTypeMouvement.setValue(null);
        txtQuantiteMouvement.clear();
        dateMouvement.setValue(LocalDate.now()); // Set default to today
    }

    public void handleEditMouvement(ActionEvent actionEvent) {
        MouvementStock selected = tableMouvements.getSelectionModel().getSelectedItem();
        if (selected != null) {
            cboTypeMouvement.setValue(selected.getType());
            txtQuantiteMouvement.setText(String.valueOf(selected.getQuantite()));
            dateMouvement.setValue(selected.getDate1());
        }
    }

    public void handleDeleteMouvement(ActionEvent actionEvent) {
        MouvementStock selectedMvt = tableMouvements.getSelectionModel().getSelectedItem();
        Article selectedArticle = tableArticles.getSelectionModel().getSelectedItem();

        if (selectedMvt != null && selectedArticle != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirmation de suppression");
            alert.setHeaderText("Supprimer ce mouvement ?");

            if (alert.showAndWait().get() == ButtonType.OK) {
                // Mise à jour du stock
                updateStockOnDelete(selectedArticle, selectedMvt);

                selectedArticle.getMouvements().remove(selectedMvt);
                articleDAO.update(selectedArticle);
                refreshMovementsTable(selectedArticle);
            }
        }
    }

    private void updateStockOnDelete(Article article, MouvementStock mouvement) {
        if ("Entrée".equals(mouvement.getType())) {
            article.setQuantiteStock(article.getQuantiteStock() - mouvement.getQuantite());
        } else {
            article.setQuantiteStock(article.getQuantiteStock() + mouvement.getQuantite());
        }
    }

    public void handleValiderMouvement(ActionEvent actionEvent) {
        Article selectedArticle = tableArticles.getSelectionModel().getSelectedItem();
        if (selectedArticle == null) {
            showError("Sélection requise", "Veuillez sélectionner un article !");
            return;
        }
        if (cboTypeMouvement.getValue() == null) {
            showError("Erreur", "Veuillez sélectionner un type de mouvement !");
            return;
        }
        if (txtQuantiteMouvement.getText().isEmpty()) {
            showError("Erreur", "Veuillez saisir une quantité !");
            return;
        }
        if (dateMouvement.getValue() == null) {
            showError("Erreur", "Veuillez sélectionner une date !");
            return;
        }

        try {
            String type = cboTypeMouvement.getValue().toString();
            int quantite = Integer.parseInt(txtQuantiteMouvement.getText());
            LocalDate date = dateMouvement.getValue();
            String motif = txtMotifMouvement.getText();


            if (quantite <= 0) {
                showError("Erreur", "La quantité doit être positive !");
                return;
            }
            Article article=selectedArticle;
            if ("Sortie".equals(type) && article.getQuantiteStock() < quantite) {
                showError("Stock Insuffisant", "Quantité en stock insuffisante !");
                return;
            }

            MouvementStock mouvement = new MouvementStock();
            mouvement.setType(type);
            mouvement.setMotif(motif);
            mouvement.setQuantite(quantite);
            mouvement.setDate(date.atStartOfDay());
            mouvement.setUtilisateur("Admin"); // Remplacer par l'utilisateur connecté

            // Mise à jour du stock
            updateStock(selectedArticle, mouvement);

            selectedArticle.getMouvements().add(mouvement);
            articleDAO.update(selectedArticle);

            refreshMovementsTable(selectedArticle);
            handleNouveauMouvement(null);
            showSuccess("Succès", "Mouvement enregistré !");

        } catch (Exception e) {
            showError("Erreur", "Données invalides !");
        }
    }

    private void updateStock(Article article, MouvementStock mouvement) {
        if ("Entrée".equals(mouvement.getType())) {
            article.setQuantiteStock(article.getQuantiteStock() + mouvement.getQuantite());
        } else {
            if (article.getQuantiteStock() - mouvement.getQuantite() < 0) {
                throw new IllegalArgumentException("Stock insuffisant !");
            }
            article.setQuantiteStock(article.getQuantiteStock() - mouvement.getQuantite());
        }
    }

    private void refreshMovementsTable(Article article) {
        mouvementsData.setAll(article.getMouvements());
        tableArticles.refresh();
        mouvementsData.clear();
        mouvementsData.addAll(article.getMouvements());
        tableMouvements.refresh();
    }
}
