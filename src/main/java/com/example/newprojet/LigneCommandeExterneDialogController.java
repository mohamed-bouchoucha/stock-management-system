package com.example.newprojet;

import com.example.newprojet.DAO.ArticleDAOImpl;
import com.example.newprojet.DAO.LigneCommandeExterneDAOImpl;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.util.StringConverter;
import com.example.newprojet.User.Article;
import com.example.newprojet.User.CommandeExterne;
import com.example.newprojet.User.LigneCommandeExterne;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class LigneCommandeExterneDialogController {

    @FXML
    private ComboBox<Article> cboArticle;

    @FXML
    private Spinner<Integer> spnQuantite;

    @FXML
    private TextField txtPrixUnitaire;

    @FXML
    private Label lblTotal;

    private Stage dialogStage;
    private CommandeExterne commandeExterne;
    private LigneCommandeExterne ligneCommandeExterne;
    private ArticleDAOImpl articleDAO;
    private LigneCommandeExterneDAOImpl ligneDAO;
    private boolean okClicked = false;

    private final NumberFormat currencyFormatter = NumberFormat.getCurrencyInstance(Locale.FRANCE);

    @FXML
    private void initialize() {
        // Initialiser le com.example.newprojet.DAO
        ligneDAO = new LigneCommandeExterneDAOImpl();

        // Configurer le spinner de quantité
        SpinnerValueFactory<Integer> valueFactory =
                new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 1000, 1);
        spnQuantite.setValueFactory(valueFactory);

        // Ajouter des écouteurs pour mettre à jour le total
        spnQuantite.valueProperty().addListener((observable, oldValue, newValue) -> {
            updateTotal();
        });

        txtPrixUnitaire.textProperty().addListener((observable, oldValue, newValue) -> {
            updateTotal();
        });

        // Configurer le convertisseur pour le ComboBox d'articles
        cboArticle.setConverter(new StringConverter<Article>() {
            @Override
            public String toString(Article article) {
                return article == null ? null : article.getReference() + " - " + article.getDesignation();
            }

            @Override
            public Article fromString(String string) {
                return null; // Non utilisé
            }
        });

        // Ajouter un écouteur pour mettre à jour le prix unitaire lorsqu'un article est sélectionné
        cboArticle.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                txtPrixUnitaire.setText(String.valueOf(newValue.getPrixUnitaire()));
                updateTotal();
            }
        });
    }

    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    public void setCommandeExterne(CommandeExterne commandeExterne) {
        this.commandeExterne = commandeExterne;
        this.ligneCommandeExterne = new LigneCommandeExterne();
    }

    public void setArticleDAO(ArticleDAOImpl articleDAO) {
        this.articleDAO = articleDAO;

        // Charger les articles
        List<Article> articles = articleDAO.findAll();
        cboArticle.setItems(FXCollections.observableArrayList(articles));
    }

    public boolean isOkClicked() {
        return okClicked;
    }

    private void updateTotal() {
        try {
            int quantite = spnQuantite.getValue();
            double prixUnitaire = Double.parseDouble(txtPrixUnitaire.getText());
            double total = quantite * prixUnitaire;
            lblTotal.setText(currencyFormatter.format(total));
        } catch (NumberFormatException e) {
            lblTotal.setText(currencyFormatter.format(0));
        }
    }

    @FXML
    private void handleOk() {
        if (isInputValid()) {
            ligneCommandeExterne.setArticle(cboArticle.getValue());
            ligneCommandeExterne.setQuantite(spnQuantite.getValue());
            ligneCommandeExterne.setPrixUnitaire(Double.parseDouble(txtPrixUnitaire.getText()));

            ligneDAO.create(ligneCommandeExterne);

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

        if (cboArticle.getValue() == null) {
            errorMessage += "Article non sélectionné!\n";
        }

        try {
            double prix = Double.parseDouble(txtPrixUnitaire.getText());
            if (prix <= 0) {
                errorMessage += "Prix unitaire doit être supérieur à 0!\n";
            }
        } catch (NumberFormatException e) {
            errorMessage += "Prix unitaire invalide!\n";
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