package com.example.newprojet;
import com.example.newprojet.DAO.FournisseurDAOImpl;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;
import com.example.newprojet.User.Fournisseur;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class FournisseurController {

    @FXML
    private TableView<Fournisseur> tableFournisseurs;

    @FXML
    private TableColumn<Fournisseur, String> colCode;

    @FXML
    private TableColumn<Fournisseur, String> colNom;

    @FXML
    private TableColumn<Fournisseur, String> colVille;

    @FXML
    private TableColumn<Fournisseur, String> colPays;

    @FXML
    private TableColumn<Fournisseur, String> colTelephone;

    @FXML
    private TableColumn<Fournisseur, String> colEmail;

    @FXML
    private TextField txtSearch;

    @FXML
    private Label lblStatus;

    private FournisseurDAOImpl fournisseurDAO;
    private ObservableList<Fournisseur> fournisseursData = FXCollections.observableArrayList();
    private FilteredList<Fournisseur> filteredData = new FilteredList<>(FXCollections.observableArrayList());

    @FXML
    public void initialize() {
        // Initialiser le com.example.newprojet.DAO
        fournisseurDAO = new FournisseurDAOImpl();

        // Configurer les colonnes de la table
        colCode.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getCode()));
        colNom.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getNom()));
        colTelephone.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getTelephone()));
        colEmail.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getEmail()));

        // Charger les données
        loadData();

        // Configurer la recherche
        filteredData = new FilteredList<>(fournisseursData, p -> true);
        txtSearch.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredData.setPredicate(fournisseur -> {
                if (newValue == null || newValue.isEmpty()) {
                    return true;
                }

                String lowerCaseFilter = newValue.toLowerCase();

                if (fournisseur.getCode().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                } else if (fournisseur.getNom().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                }
                return false;
            });
            updateStatusLabel();
        });

        SortedList<Fournisseur> sortedData = new SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(tableFournisseurs.comparatorProperty());
        tableFournisseurs.setItems(sortedData);

        // Double-clic pour éditer
        tableFournisseurs.setRowFactory(tv -> {
            TableRow<Fournisseur> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    handleEdit();
                }
            });
            return row;
        });
    }

    private void loadData() {
        fournisseursData.clear();
        List<Fournisseur> fournisseurs = fournisseurDAO.findAll();
        fournisseursData.addAll(fournisseurs);
        updateStatusLabel();
    }

    private void updateStatusLabel() {
        lblStatus.setText(filteredData.size() + " fournisseur(s)");
    }

    @FXML
    private void handleNew() {
        Fournisseur fournisseur = new Fournisseur();
        boolean okClicked = showEditDialog(fournisseur, "Nouveau Fournisseur");

        if (okClicked) {
            fournisseurDAO.create(fournisseur);
            loadData();
        }
    }

    @FXML
    private void handleEdit() {
        Fournisseur selectedFournisseur = tableFournisseurs.getSelectionModel().getSelectedItem();
        if (selectedFournisseur != null) {
            boolean okClicked = showEditDialog(selectedFournisseur, "Modifier Fournisseur");

            if (okClicked) {
                fournisseurDAO.update(selectedFournisseur);
                loadData();
            }
        } else {
            showAlert(Alert.AlertType.WARNING, "Aucune sélection",
                    "Aucun fournisseur sélectionné", "Veuillez sélectionner un fournisseur dans la table.");
        }
    }

    @FXML
    private void handleDelete() {
        Fournisseur selectedFournisseur = tableFournisseurs.getSelectionModel().getSelectedItem();
        if (selectedFournisseur != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirmation de suppression");
            alert.setHeaderText("Supprimer le fournisseur " + selectedFournisseur.getNom());
            alert.setContentText("Êtes-vous sûr de vouloir supprimer ce fournisseur ?");

            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                fournisseurDAO.delete(selectedFournisseur);
                loadData();
            }
        } else {
            showAlert(Alert.AlertType.WARNING, "Aucune sélection",
                    "Aucun fournisseur sélectionné", "Veuillez sélectionner un fournisseur dans la table.");
        }
    }

    @FXML
    private void handleRefresh() {
        loadData();
    }

    private boolean showEditDialog(Fournisseur fournisseur, String title) {
        try {
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(getClass().getResource("/com/example/newprojet/FournisseurEditDialog.fxml"));
            Parent page = loader.load();

            Stage dialogStage = new Stage();
            dialogStage.setTitle(title);
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(tableFournisseurs.getScene().getWindow());
            Scene scene = new Scene(page);
            dialogStage.setScene(scene);

            FournisseurEditDialogController controller = loader.getController();
            controller.setDialogStage(dialogStage);
            controller.setFournisseur(fournisseur);

            dialogStage.showAndWait();

            return controller.isOkClicked();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Erreur",
                    "Erreur lors de l'ouverture de la fenêtre", e.getMessage());
            return false;
        }
    }

    private void showAlert(Alert.AlertType type, String title, String header, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
