package com.example.newprojet;

import com.example.newprojet.DAO.ArticleDAOImpl;
import com.example.newprojet.DAO.InventaireDAOImpl;
import com.example.newprojet.DAO.LocalStockageDAOImpl;
import com.example.newprojet.User.Article;
import com.example.newprojet.User.Inventaire;
import com.example.newprojet.User.Inventaire.LigneInventaire;
import com.example.newprojet.User.LocalStockage;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import java.io.FileOutputStream;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * Contrôleur pour la vue de gestion des inventaires.
 */
public class InventaireController {

    @FXML public Button btnFiltrer;
    @FXML public Button btnReinitialiser;
    @FXML  public Button btnImprimer;
    // Composants FXML pour la liste des inventaires
    @FXML
    private TableView<Inventaire> tableInventaires;
    @FXML
    private TableColumn<Inventaire, String> colReference;
    @FXML
    private TableColumn<Inventaire, LocalDate> colDate;
    @FXML
    private TableColumn<Inventaire, String> colLocal;
    @FXML
    private TableColumn<Inventaire, String> colResponsable;
    @FXML
    private TableColumn<Inventaire, String> colEtat;

    // Composants FXML pour les filtres
    @FXML
    private ComboBox<String> cmbFiltreEtat;
    @FXML
    private ComboBox<LocalStockage> cmbFiltreLocal;
    @FXML
    private DatePicker dateDebut;
    @FXML
    private DatePicker dateFin;

    // Composants FXML pour les détails de l'inventaire
    @FXML
    private TextField txtReference;
    @FXML
    private DatePicker dateInventaire;
    @FXML
    private ComboBox<LocalStockage> cmbLocal;
    @FXML
    private TextField txtResponsable;
    @FXML
    private ComboBox<String> cmbEtat;
    @FXML
    private TextField txtDescription;

    // Composants FXML pour les lignes d'inventaire
    @FXML
    private TableView<LigneInventaire> tableLignes;
    @FXML
    private TableColumn<LigneInventaire, String> colArticle;
    @FXML
    private TableColumn<LigneInventaire, Integer> colTheorique;
    @FXML
    private TableColumn<LigneInventaire, Integer> colReelle;
    @FXML
    private TableColumn<LigneInventaire, Integer> colEcart;

    // Boutons
    @FXML
    private Button btnNouveau;
    @FXML
    private Button btnModifier;
    @FXML
    private Button btnSupprimer;
    @FXML
    private Button btnValider;
    @FXML
    private Button btnEnregistrer;
    @FXML
    private Button btnAnnuler;
    @FXML
    private Button btnAjouterLigne;
    @FXML
    private Button btnModifierLigne;
    @FXML
    private Button btnSupprimerLigne;
    @FXML
    private Button btnGenererLignes;

    @FXML
    private Button btnFermer;
    // DAOs
    private InventaireDAOImpl inventaireDAO;
    private LocalStockageDAOImpl localDAO;
    private ArticleDAOImpl articleDAO;

    // Données
    private ObservableList<Inventaire> inventaires;
    private Inventaire inventaireActuel;
    private boolean nouveauInventaire;

    /**
     * Initialise le contrôleur.
     */
    @FXML
    public void initialize() {
        // Initialiser les DAOs
        inventaireDAO = new InventaireDAOImpl();
        localDAO = new LocalStockageDAOImpl();
        articleDAO = new ArticleDAOImpl();

        // Configurer les colonnes du tableau des inventaires
        colReference.setCellValueFactory(cellData -> cellData.getValue().referenceProperty());
        colDate.setCellValueFactory(new PropertyValueFactory<>("dateInventaire"));
        colLocal.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getLocalStockage() != null ?
                        cellData.getValue().getLocalStockage().getNom() : ""));
        colResponsable.setCellValueFactory(cellData -> cellData.getValue().responsableProperty());
        colEtat.setCellValueFactory(cellData -> cellData.getValue().etatProperty());

        // Configurer les colonnes du tableau des lignes d'inventaire
        colArticle.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getArticle() != null ?
                        cellData.getValue().getArticle().getDesignation() : ""));
        colTheorique.setCellValueFactory(cellData -> cellData.getValue().quantiteTheoriqueProperty().asObject());
        colReelle.setCellValueFactory(cellData -> cellData.getValue().quantiteReelleProperty().asObject());
        colEcart.setCellValueFactory(cellData ->
                new SimpleIntegerProperty(cellData.getValue().calculerEcart()).asObject());

        // Configurer les ComboBox
        initComboBoxes();

        // Charger les données
        chargerInventaires();

        // Ajouter un écouteur pour la sélection d'inventaire
        tableInventaires.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> afficherDetailsInventaire(newValue));

        // Désactiver les boutons de modification des lignes au démarrage
        desactiverBoutonsLignes(true);
    }

    /**
     * Initialise les ComboBox.
     */
    private void initComboBoxes() {
        // États possibles pour un inventaire
        ObservableList<String> etats = FXCollections.observableArrayList(
                "BROUILLON", "EN_COURS", "TERMINÉ");

        cmbFiltreEtat.setItems(etats);
        cmbEtat.setItems(etats);

        // Locaux de stockage
        List<LocalStockage> locaux = localDAO.findAll();
        ObservableList<LocalStockage> locauxObservable = FXCollections.observableArrayList(locaux);

        cmbFiltreLocal.setItems(locauxObservable);
        cmbLocal.setItems(locauxObservable);

        // Convertisseur pour afficher le nom du local dans les ComboBox
        StringConverter<LocalStockage> localConverter = new StringConverter<>() {
            @Override
            public String toString(LocalStockage local) {
                return local != null ? local.getNom() : "";
            }

            @Override
            public LocalStockage fromString(String string) {
                return null; // Non utilisé
            }
        };

        cmbFiltreLocal.setConverter(localConverter);
        cmbLocal.setConverter(localConverter);
    }

    /**
     * Charge la liste des inventaires.
     */
    private void chargerInventaires() {
        List<Inventaire> listeInventaires = inventaireDAO.findAll();
        inventaires = FXCollections.observableArrayList(listeInventaires);
        tableInventaires.setItems(inventaires);
    }

    /**
     * Affiche les détails d'un inventaire sélectionné.
     *
     * @param inventaire L'inventaire à afficher
     */
    private void afficherDetailsInventaire(Inventaire inventaire) {
        inventaireActuel = inventaire;

        if (inventaire != null) {
            // Remplir les champs avec les données de l'inventaire
            txtReference.setText(inventaire.getReference());
            dateInventaire.setValue(inventaire.getDateInventaire());
            cmbLocal.setValue(inventaire.getLocalStockage());
            txtResponsable.setText(inventaire.getResponsable());
            cmbEtat.setValue(inventaire.getEtat());
            txtDescription.setText(inventaire.getDescription());

            // Charger les lignes d'inventaire
            tableLignes.setItems(FXCollections.observableArrayList(inventaire.getLignesInventaire()));

            // Activer/désactiver les boutons selon l'état
            boolean estTermine = "TERMINÉ".equals(inventaire.getEtat());
            desactiverChampsEdition(estTermine);
            btnValider.setDisable(estTermine);
            btnModifier.setDisable(estTermine);
            desactiverBoutonsLignes(estTermine);
        } else {
            // Effacer les champs
            viderChamps();
            tableLignes.setItems(null);
            desactiverChampsEdition(true);
            btnValider.setDisable(true);
            btnModifier.setDisable(true);
            desactiverBoutonsLignes(true);
        }
    }

    /**
     * Vide les champs de saisie.
     */
    private void viderChamps() {
        txtReference.clear();
        dateInventaire.setValue(LocalDate.now());
        cmbLocal.setValue(null);
        txtResponsable.clear();
        cmbEtat.setValue("BROUILLON");
        txtDescription.clear();
    }

    /**
     * Active ou désactive les champs d'édition.
     *
     * @param desactiver true pour désactiver, false pour activer
     */
    private void desactiverChampsEdition(boolean desactiver) {
        txtReference.setDisable(desactiver);
        dateInventaire.setDisable(desactiver);
        cmbLocal.setDisable(desactiver);
        txtResponsable.setDisable(desactiver);
        cmbEtat.setDisable(desactiver);
        txtDescription.setDisable(desactiver);
        btnEnregistrer.setDisable(desactiver);
        btnAnnuler.setDisable(desactiver);
    }

    /**
     * Active ou désactive les boutons de gestion des lignes d'inventaire.
     *
     * @param desactiver true pour désactiver, false pour activer
     */
    private void desactiverBoutonsLignes(boolean desactiver) {
        btnAjouterLigne.setDisable(desactiver);
        btnModifierLigne.setDisable(desactiver);
        btnSupprimerLigne.setDisable(desactiver);
        btnGenererLignes.setDisable(desactiver);
    }

    /**
     * Gère le clic sur le bouton Nouveau.
     */
    @FXML
    private void handleNouveau() {
        viderChamps();
        inventaireActuel = new Inventaire();
        nouveauInventaire = true;
        desactiverChampsEdition(false);
        desactiverBoutonsLignes(true);
        tableLignes.setItems(FXCollections.observableArrayList());
    }

    /**
     * Gère le clic sur le bouton Modifier.
     */
    @FXML
    private void handleModifier() {
        if (inventaireActuel != null && !"TERMINÉ".equals(inventaireActuel.getEtat())) {
            nouveauInventaire = false;
            desactiverChampsEdition(false);
            desactiverBoutonsLignes(false);
        }
    }

    /**
     * Gère le clic sur le bouton Supprimer.
     */
    @FXML
    private void handleSupprimer() throws SQLException {
        if (inventaireActuel != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirmation de suppression");
            alert.setHeaderText("Supprimer l'inventaire");
            alert.setContentText("Êtes-vous sûr de vouloir supprimer cet inventaire ?");

            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                inventaireDAO.delete(inventaireActuel);
                chargerInventaires();
                inventaireActuel = null;
                afficherDetailsInventaire(null);
            }
        }
    }

    /**
     * Gère le clic sur le bouton Valider.
     */
    @FXML
    private void handleValider() {
        if (inventaireActuel != null && !"TERMINÉ".equals(inventaireActuel.getEtat())) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirmation de validation");
            alert.setHeaderText("Valider l'inventaire");
            alert.setContentText("Êtes-vous sûr de vouloir valider cet inventaire ? Cette action mettra à jour les stocks et ne pourra pas être annulée.");

            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                boolean success = inventaireDAO.validerInventaire(inventaireActuel);

                if (success) {
                    inventaireActuel.setEtat("TERMINÉ");
                    chargerInventaires();
                    afficherDetailsInventaire(inventaireActuel);

                    Alert successAlert = new Alert(Alert.AlertType.INFORMATION);
                    successAlert.setTitle("Validation réussie");
                    successAlert.setHeaderText(null);
                    successAlert.setContentText("L'inventaire a été validé avec succès et les stocks ont été mis à jour.");
                    successAlert.showAndWait();
                } else {
                    Alert errorAlert = new Alert(Alert.AlertType.ERROR);
                    errorAlert.setTitle("Erreur de validation");
                    errorAlert.setHeaderText(null);
                    errorAlert.setContentText("Une erreur s'est produite lors de la validation de l'inventaire.");
                    errorAlert.showAndWait();
                }
            }
        }
    }

    /**
     * Gère le clic sur le bouton Enregistrer.
     */
    @FXML
    private void handleEnregistrer() {
        if (isInputValid()) {
            // Mettre à jour les données de l'inventaire
            inventaireActuel.setReference(txtReference.getText());
            inventaireActuel.setDateInventaire(dateInventaire.getValue());
            inventaireActuel.setLocalStockage(cmbLocal.getValue());
            inventaireActuel.setResponsable(txtResponsable.getText());
            inventaireActuel.setEtat(cmbEtat.getValue());
            inventaireActuel.setDescription(txtDescription.getText());

            // Sauvegarder l'inventaire
            if (nouveauInventaire) {
                inventaireDAO.create(inventaireActuel);
            } else {
                inventaireDAO.update(inventaireActuel);
            }

            // Recharger la liste et désactiver l'édition
            chargerInventaires();
            desactiverChampsEdition(true);
            desactiverBoutonsLignes(false);
            nouveauInventaire = false;

            // Sélectionner l'inventaire dans la table
            tableInventaires.getSelectionModel().select(inventaireActuel);
        }
    }

    /**
     * Gère le clic sur le bouton Annuler.
     */
    @FXML
    private void handleAnnuler() {
        if (nouveauInventaire) {
            inventaireActuel = null;
            afficherDetailsInventaire(null);
        } else {
            afficherDetailsInventaire(inventaireActuel);
        }
        desactiverChampsEdition(true);
    }

    /**
     * Gère le clic sur le bouton Ajouter Ligne.
     */
    @FXML
    private void handleAjouterLigne() {
        if (inventaireActuel != null) {
            try {
                // Charger la vue de dialogue pour ajouter une ligne
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/newprojet/LigneInventaireDialog.fxml"));
                Parent root = loader.load();

                // Configurer le contrôleur
                LigneInventaireDialogController controller = loader.getController();
                controller.setInventaire(inventaireActuel);

                // Créer et afficher la fenêtre de dialogue
                Stage dialogStage = new Stage();
                dialogStage.setTitle("Ajouter une ligne d'inventaire");
                dialogStage.initModality(Modality.WINDOW_MODAL);
                dialogStage.initOwner(btnAjouterLigne.getScene().getWindow());
                dialogStage.setScene(new Scene(root));
                controller.setDialogStage(dialogStage);
                dialogStage.showAndWait();

                // Si une ligne a été ajoutée, mettre à jour la table
                if (controller.isConfirmeClicked()) {
                    tableLignes.setItems(FXCollections.observableArrayList(inventaireActuel.getLignesInventaire()));
                    inventaireDAO.update(inventaireActuel);
                }
            } catch (IOException e) {
                e.printStackTrace();
                showErrorAlert("Erreur lors de l'ouverture du dialogue: " + e.getMessage());
            }
        }
    }

    /**
     * Gère le clic sur le bouton Modifier Ligne.
     */
    @FXML
    private void handleModifierLigne() {
        LigneInventaire ligne = tableLignes.getSelectionModel().getSelectedItem();
        if (ligne != null) {
            try {
                // Charger la vue de dialogue pour modifier une ligne
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/newprojet/LigneInventaireDialog.fxml"));
                Parent root = loader.load();

                // Configurer le contrôleur
                LigneInventaireDialogController controller = loader.getController();
                controller.setInventaire(inventaireActuel);
                controller.setLigneInventaire(ligne);

                // Créer et afficher la fenêtre de dialogue
                Stage dialogStage = new Stage();
                dialogStage.setTitle("Modifier une ligne d'inventaire");
                dialogStage.initModality(Modality.WINDOW_MODAL);
                dialogStage.initOwner(btnModifierLigne.getScene().getWindow());
                dialogStage.setScene(new Scene(root));
                controller.setDialogStage(dialogStage);
                dialogStage.showAndWait();

                // Si une ligne a été modifiée, mettre à jour la table
                if (controller.isConfirmeClicked()) {
                    tableLignes.setItems(FXCollections.observableArrayList(inventaireActuel.getLignesInventaire()));
                    inventaireDAO.update(inventaireActuel);
                }
            } catch (IOException e) {
                e.printStackTrace();
                showErrorAlert("Erreur lors de l'ouverture du dialogue: " + e.getMessage());
            }
        } else {
            showErrorAlert("Veuillez sélectionner une ligne à modifier.");
        }
    }

    /**
     * Gère le clic sur le bouton Supprimer Ligne.
     */
    @FXML
    private void handleSupprimerLigne() {
        LigneInventaire ligne = tableLignes.getSelectionModel().getSelectedItem();
        if (ligne != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirmation de suppression");
            alert.setHeaderText("Supprimer la ligne d'inventaire");
            alert.setContentText("Êtes-vous sûr de vouloir supprimer cette ligne d'inventaire ?");

            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                inventaireActuel.removeLigneInventaire(ligne);
                tableLignes.setItems(FXCollections.observableArrayList(inventaireActuel.getLignesInventaire()));
                inventaireDAO.update(inventaireActuel);
            }
        } else {
            showErrorAlert("Veuillez sélectionner une ligne à supprimer.");
        }
    }

    /**
     * Gère le clic sur le bouton Générer Lignes.
     * Cette méthode génère automatiquement des lignes d'inventaire pour tous les articles
     * présents dans le local de stockage sélectionné.
     */
    @FXML
    private void handleGenererLignes() {
        if (inventaireActuel != null && inventaireActuel.getLocalStockage() != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirmation de génération");
            alert.setHeaderText("Générer les lignes d'inventaire");
            alert.setContentText("Êtes-vous sûr de vouloir générer automatiquement les lignes d'inventaire pour tous les articles du local ? Les lignes existantes seront remplacées.");

            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                // Récupérer tous les articles
                List<Article> articles = articleDAO.findAll();

                // Vider les lignes existantes
                inventaireActuel.clearLignesInventaire();

                // Créer une ligne pour chaque article
                for (Article article : articles) {
                    LigneInventaire ligne = new LigneInventaire(
                            0, article, article.getQuantiteStock(), article.getQuantiteStock(), "");
                    inventaireActuel.addLigneInventaire(ligne);
                }

                // Mettre à jour la table et sauvegarder
                tableLignes.setItems(FXCollections.observableArrayList(inventaireActuel.getLignesInventaire()));
                inventaireDAO.update(inventaireActuel);

                Alert successAlert = new Alert(Alert.AlertType.INFORMATION);
                successAlert.setTitle("Génération réussie");
                successAlert.setHeaderText(null);
                successAlert.setContentText("Les lignes d'inventaire ont été générées avec succès.");
                successAlert.showAndWait();
            }
        } else {
            showErrorAlert("Veuillez d'abord sélectionner un local de stockage pour l'inventaire.");
        }
    }

    /**
     * Gère le clic sur le bouton Filtrer.
     */
    @FXML
    private void handleFiltrer() {
        String etat = cmbFiltreEtat.getValue();
        LocalStockage local = cmbFiltreLocal.getValue();
        LocalDate debut = dateDebut.getValue();
        LocalDate fin = dateFin.getValue();

        List<Inventaire> listeInventaires;

        if (etat != null && !etat.isEmpty()) {
            listeInventaires = inventaireDAO.findByEtat(etat);
        } else if (local != null) {
            listeInventaires = inventaireDAO.findByLocal(local.getCode1());
        } else if (debut != null && fin != null) {
            listeInventaires = inventaireDAO.findByPeriode(debut, fin);
        } else {
            listeInventaires = inventaireDAO.findAll();
        }

        inventaires = FXCollections.observableArrayList(listeInventaires);
        tableInventaires.setItems(inventaires);
    }

    /**
     * Gère le clic sur le bouton Réinitialiser.
     */
    @FXML
    private void handleReinitialiser() {
        cmbFiltreEtat.setValue(null);
        cmbFiltreLocal.setValue(null);
        dateDebut.setValue(null);
        dateFin.setValue(null);
        chargerInventaires();
    }

    /**


    /**
     * Gère le clic sur le bouton Fermer.
     */
    @FXML
    private void handleFermer() {
        Stage stage = (Stage) btnFermer.getScene().getWindow();
        stage.close();
    }

    /**
     * Vérifie si les données saisies sont valides.
     *
     * @return true si les données sont valides, false sinon
     */
    private boolean isInputValid() {
        String errorMessage = "";

        if (txtReference.getText() == null || txtReference.getText().isEmpty()) {
            errorMessage += "La référence ne peut pas être vide.\n";
        }

        if (dateInventaire.getValue() == null) {
            errorMessage += "La date d'inventaire ne peut pas être vide.\n";
        }

        if (cmbLocal.getValue() == null) {
            errorMessage += "Veuillez sélectionner un local de stockage.\n";
        }

        if (txtResponsable.getText() == null || txtResponsable.getText().isEmpty()) {
            errorMessage += "Le responsable ne peut pas être vide.\n";
        }

        if (cmbEtat.getValue() == null) {
            errorMessage += "Veuillez sélectionner un état.\n";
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

    /**
     * Affiche une alerte d'erreur.
     *
     * @param message Le message d'erreur
     */
    private void showErrorAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erreur");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void exporterInventairePDF() {
        // Vérifier qu'il y a un inventaire sélectionné avec des lignes
        if (inventaireActuel == null || inventaireActuel.getLignesInventaire().isEmpty()) {
            AlertUtils.showWarningAlert("Aucune donnée", "Il n'y a aucune donnée à exporter.");
            return;
        }

        // Récupérer les lignes d'inventaire
        List<LigneInventaire> lignes = inventaireActuel.getLignesInventaire();

        // Créer un sélecteur de fichier
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Enregistrer le rapport d'inventaire");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Fichiers PDF (.pdf)", "*.pdf"));

        // Nom de fichier par défaut
        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        fileChooser.setInitialFileName("inventaire_" + inventaireActuel.getReference() + "_" + dateStr + ".pdf");

        // Afficher le dialogue
        File file = fileChooser.showSaveDialog(btnImprimer.getScene().getWindow());
        if (file == null) return;

        try {
            // Générer le PDF
            genererPDF(lignes, file);

            // Afficher confirmation
            AlertUtils.showInfoAlert("Export réussi",
                    "Fichier exporté : " + file.getAbsolutePath());

            // Ouvrir le PDF
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(file);
            }
        } catch (Exception e) {
            AlertUtils.showErrorAlert("Erreur d'export",
                    "Échec de l'export PDF : " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Méthode de génération PDF (exemple simplifié)
    private void genererPDF(List<LigneInventaire> lignes, File file) throws Exception {
        Document document = new Document();
        PdfWriter.getInstance(document, new FileOutputStream(file));

        document.open();

        // Titre
        document.add(new Paragraph("Rapport d'inventaire - " + inventaireActuel.getReference(),
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18)));

        // Métadonnées
        Paragraph meta = new Paragraph();
        meta.add("Date : " + inventaireActuel.getDateInventaire() + "\n");
        meta.add("Local : " + inventaireActuel.getLocalStockage().getNom() + "\n");
        meta.add("Responsable : " + inventaireActuel.getResponsable());
        document.add(meta);

        // Tableau des lignes
        PdfPTable table = new PdfPTable(5);
        table.addCell("Article");
        table.addCell("Référence");
        table.addCell("Quantité théorique");
        table.addCell("Quantité réelle");
        table.addCell("Écart");

        for (LigneInventaire ligne : lignes) {
            Article a = ligne.getArticle();
            table.addCell(a.getDesignation());
            table.addCell(a.getReference());
            table.addCell(String.valueOf(ligne.getQuantiteTheorique()));
            table.addCell(String.valueOf(ligne.getQuantiteReelle()));
            table.addCell(String.valueOf(ligne.calculerEcart()));
        }

        document.add(table);
        document.close();
    }
}