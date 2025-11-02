package com.example.newprojet;

import com.example.newprojet.DAO.ArticleDAOImpl;
import com.example.newprojet.User.Article;
import com.example.newprojet.User.Inventaire;
import com.example.newprojet.User.Inventaire.LigneInventaire;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.net.URL;
import java.util.ResourceBundle;

/**
 * Contrôleur pour le dialogue d'ajout/modification d'une ligne d'inventaire.
 */
public class LigneInventaireDialogController implements Initializable {

    @FXML
    private ComboBox<Article> cmbArticle;

    @FXML
    private TextField txtRechercheArticle;

    @FXML
    private Label lblCategorie;

    @FXML
    private Label lblType;

    @FXML
    private Spinner<Integer> spinTheorique;

    @FXML
    private Spinner<Integer> spinReelle;

    @FXML
    private Label lblEcart;

    @FXML
    private TextArea txtObservations;

    @FXML
    private Button btnConfirmer;

    @FXML
    private Button btnAnnuler;

    private ArticleDAOImpl articleDAO;
    private Stage dialogStage;
    private Inventaire inventaire;
    private LigneInventaire ligneInventaire;
    private boolean confirmeClicked = false;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Initialiser le com.example.newprojet.DAO
        articleDAO = new ArticleDAOImpl();

        // Configurer le ComboBox des articles
        cmbArticle.setItems(FXCollections.observableArrayList(articleDAO.findAll()));
        cmbArticle.setConverter(new StringConverter<Article>() {
            @Override
            public String toString(Article article) {
                return article != null ? article.getReference() + " - " + article.getDesignation() : "";
            }

            @Override
            public Article fromString(String string) {
                return null; // Non utilisé
            }
        });

        // Initialiser les Spinners
        SpinnerValueFactory<Integer> theoriqueFactory =
                new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 10000, 0);
        spinTheorique.setValueFactory(theoriqueFactory);

        SpinnerValueFactory<Integer> reelleFactory =
                new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 10000, 0);
        spinReelle.setValueFactory(reelleFactory);

        // Ajouter un écouteur pour la recherche d'article
        txtRechercheArticle.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null && !newValue.isEmpty()) {
                cmbArticle.setItems(FXCollections.observableArrayList(
                        articleDAO.findAll().stream()
                                .filter(a -> a.getDesignation().toLowerCase().contains(newValue.toLowerCase()) ||
                                        a.getReference().toLowerCase().contains(newValue.toLowerCase()))
                                .toList()
                ));
            } else {
                cmbArticle.setItems(FXCollections.observableArrayList(articleDAO.findAll()));
            }
        });

        // Ajouter un écouteur pour la sélection d'article
        cmbArticle.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null) {
                lblCategorie.setText(newValue.getCategorie());
                lblType.setText(newValue.isConsommable() ? "Consommable" : "Durable");

                // Mettre à jour la quantité théorique avec le stock actuel
                spinTheorique.getValueFactory().setValue(newValue.getQuantiteStock());
                spinReelle.getValueFactory().setValue(newValue.getQuantiteStock());

                // Mettre à jour l'écart
                updateEcart();
            } else {
                lblCategorie.setText("-");
                lblType.setText("-");
            }
        });

        // Ajouter des écouteurs pour les spinners
        spinTheorique.valueProperty().addListener((obs, oldValue, newValue) -> updateEcart());
        spinReelle.valueProperty().addListener((obs, oldValue, newValue) -> updateEcart());
    }

    /**
     * Met à jour l'affichage de l'écart.
     */
    private void updateEcart() {
        int theorique = spinTheorique.getValue();
        int reelle = spinReelle.getValue();
        int ecart = reelle - theorique;

        lblEcart.setText(String.valueOf(ecart));

        // Changer la couleur selon l'écart
        if (ecart < 0) {
            lblEcart.setStyle("-fx-text-fill: red;");
        } else if (ecart > 0) {
            lblEcart.setStyle("-fx-text-fill: green;");
        } else {
            lblEcart.setStyle("-fx-text-fill: black;");
        }
    }

    /**
     * Définit la fenêtre de dialogue.
     *
     * @param dialogStage La fenêtre de dialogue
     */
    public void setDialogStage(Stage dialogStage) {
        this.dialogStage = dialogStage;
    }

    /**
     * Définit l'inventaire associé.
     *
     * @param inventaire L'inventaire
     */
    public void setInventaire(Inventaire inventaire) {
        this.inventaire = inventaire;
    }

    /**
     * Définit la ligne d'inventaire à éditer.
     *
     * @param ligneInventaire La ligne d'inventaire
     */
    public void setLigneInventaire(LigneInventaire ligneInventaire) {
        this.ligneInventaire = ligneInventaire;

        if (ligneInventaire != null) {
            // Mode édition
            cmbArticle.setValue(ligneInventaire.getArticle());
            spinTheorique.getValueFactory().setValue(ligneInventaire.getQuantiteTheorique());
            spinReelle.getValueFactory().setValue(ligneInventaire.getQuantiteReelle());
            txtObservations.setText(ligneInventaire.getObservations());

            // Désactiver la modification de l'article
            cmbArticle.setDisable(true);
            txtRechercheArticle.setDisable(true);
        }
    }

    /**
     * Indique si l'utilisateur a cliqué sur Confirmer.
     *
     * @return true si l'utilisateur a confirmé, false sinon
     */
    public boolean isConfirmeClicked() {
        return confirmeClicked;
    }

    /**
     * Gère le clic sur le bouton Confirmer.
     */
    @FXML
    private void handleConfirmer() {
        if (isInputValid()) {
            Article article = cmbArticle.getValue();
            int quantiteTheorique = spinTheorique.getValue();
            int quantiteReelle = spinReelle.getValue();
            String observations = txtObservations.getText();

            if (ligneInventaire == null) {
                // Mode création
                ligneInventaire = new LigneInventaire(0, article, quantiteTheorique, quantiteReelle, observations);
                inventaire.addLigneInventaire(ligneInventaire);
            } else {
                // Mode édition
                ligneInventaire.setQuantiteTheorique(quantiteTheorique);
                ligneInventaire.setQuantiteReelle(quantiteReelle);
                ligneInventaire.setObservations(observations);
            }

            confirmeClicked = true;
            dialogStage.close();
        }
    }

    /**
     * Gère le clic sur le bouton Annuler.
     */
    @FXML
    private void handleAnnuler() {
        dialogStage.close();
    }

    /**
     * Vérifie si les données saisies sont valides.
     *
     * @return true si les données sont valides, false sinon
     */
    private boolean isInputValid() {
        String errorMessage = "";

        if (cmbArticle.getValue() == null) {
            errorMessage += "Aucun article sélectionné!\n";
        } else {
            // Vérifier les doublons uniquement en mode création
            if (ligneInventaire == null) {
                boolean articleExiste = inventaire.getLignesInventaire().stream()
                        .anyMatch(l -> l.getArticle().equals(cmbArticle.getValue()));
                if (articleExiste) {
                    errorMessage += "Cet article est déjà présent dans l'inventaire!\n";
                }
            }
        }

        if (spinTheorique.getValue() == null) {
            errorMessage += "Quantité théorique invalide!\n";
        }

        if (spinReelle.getValue() == null) {
            errorMessage += "Quantité réelle invalide!\n";
        }

        if (errorMessage.isEmpty()) {
            return true;
        } else {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Données invalides");
            alert.setHeaderText("Veuillez corriger les erreurs suivantes:");
            alert.setContentText(errorMessage);
            alert.showAndWait();

            return false;
        }
    }
}