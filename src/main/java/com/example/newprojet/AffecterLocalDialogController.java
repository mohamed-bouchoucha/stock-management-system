package com.example.newprojet;
import com.example.newprojet.DAO.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.stage.Stage;
import com.example.newprojet.User.Article;
import com.example.newprojet.User.LocalStockage;

public class AffecterLocalDialogController {

    @FXML
    private Label lblArticle;

    @FXML
    private ComboBox<LocalStockage> cboLocal;

    @FXML
    private Spinner<Integer> spnQuantite;

    @FXML
    private Button btnOK;

    @FXML
    private Button btnCancel;

    private Article article;
    private LocalStockageDAOImpl localDAO;
    private ObservableList<LocalStockage> locauxData = FXCollections.observableArrayList();
    private boolean affectationConfirmee = false;

    public void initialize() {
        localDAO = new LocalStockageDAOImpl();

        // Initialiser la liste des locaux
        locauxData.addAll(localDAO.findAll());
        cboLocal.setItems(locauxData);

        // Configurer le spinner
        SpinnerValueFactory<Integer> valueFactory =
                new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 1000, 1);
        spnQuantite.setValueFactory(valueFactory);

        // Ajouter un écouteur pour le changement de local
        cboLocal.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && article != null) {
                // Vérifier la quantité disponible dans le stock global
                int maxQuantite = article.getQuantiteStock();

                // Mettre à jour le spinner avec la nouvelle valeur maximale
                SpinnerValueFactory<Integer> newValueFactory =
                        new SpinnerValueFactory.IntegerSpinnerValueFactory(1, maxQuantite, 1);
                spnQuantite.setValueFactory(newValueFactory);
            }
        });
    }

    /**
     * Définit l'article à affecter à un local
     * @param article L'article à affecter
     */
    public void setArticle(Article article) {
        this.article = article;

        if (article != null) {
            // Afficher les informations de l'article
            lblArticle.setText(article.getReference() + " - " + article.getDesignation());

            // Configurer le spinner avec la quantité disponible
            int maxQuantite = article.getQuantiteStock();
            SpinnerValueFactory<Integer> valueFactory =
                    new SpinnerValueFactory.IntegerSpinnerValueFactory(1, maxQuantite, 1);
            spnQuantite.setValueFactory(valueFactory);
        }
    }

    /**
     * Gère l'événement du bouton OK
     * @param event L'événement
     */
    @FXML
    private void handleOK(ActionEvent event) {
        if (validerFormulaire()) {
            // Récupérer les valeurs
            LocalStockage local = cboLocal.getValue();
            int quantite = spnQuantite.getValue();

            // Affecter l'article au local
            local.ajouterArticle(article, quantite);

            // Mettre à jour le local dans la base de données
            localDAO.update(local);

            // Marquer l'affectation comme confirmée
            affectationConfirmee = true;

            // Fermer la fenêtre
            Stage stage = (Stage) btnOK.getScene().getWindow();
            stage.close();
        }
    }

    /**
     * Gère l'événement du bouton Annuler
     * @param event L'événement
     */
    @FXML
    private void handleCancel(ActionEvent event) {
        // Fermer la fenêtre sans rien faire
        Stage stage = (Stage) btnCancel.getScene().getWindow();
        stage.close();
    }

    /**
     * Valide le formulaire avant de procéder à l'affectation
     * @return true si le formulaire est valide, false sinon
     */
    private boolean validerFormulaire() {
        // Vérifier si un local est sélectionné
        if (cboLocal.getValue() == null) {
            afficherErreur("Veuillez sélectionner un local de stockage.");
            return false;
        }

        // Vérifier si la quantité est valide
        if (spnQuantite.getValue() == null || spnQuantite.getValue() <= 0) {
            afficherErreur("Veuillez entrer une quantité valide.");
            return false;
        }

        // Vérifier si la quantité ne dépasse pas le stock disponible
        if (spnQuantite.getValue() > article.getQuantiteStock()) {
            afficherErreur("La quantité demandée dépasse le stock disponible.");
            return false;
        }

        return true;
    }

    /**
     * Affiche une boîte de dialogue d'erreur
     * @param message Le message d'erreur
     */
    private void afficherErreur(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erreur");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Indique si l'affectation a été confirmée
     * @return true si l'affectation a été confirmée, false sinon
     */
    public boolean isAffectationConfirmee() {
        return affectationConfirmee;
    }

    /**
     * Retourne le local sélectionné
     * @return Le local sélectionné
     */
    public LocalStockage getLocalSelectionne() {
        return cboLocal.getValue();
    }

    /**
     * Retourne la quantité saisie
     * @return La quantité saisie
     */
    public int getQuantiteSaisie() {
        return spnQuantite.getValue();
    }
}