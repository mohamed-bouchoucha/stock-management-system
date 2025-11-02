package com.example.newprojet;


import com.example.newprojet.DAO.LocalStockageDAOImpl;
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
import com.example.newprojet.User.LocalStockage;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class LocalStockageController {

    @FXML
    private TableView<LocalStockage> tableLocaux;

    @FXML
    private TableColumn<LocalStockage, String> colCode;

    @FXML
    private TableColumn<LocalStockage, String> colNom;

    @FXML
    private TableColumn<LocalStockage, String> colType;
//
//    @FXML
//    private TableColumn<LocalStockage, Integer> colCapacite;
//
//    @FXML
//    private TableColumn<LocalStockage, String> colEmplacement;

    @FXML
    private TextField txtSearch;

    @FXML
    private Label lblStatus;

    private LocalStockageDAOImpl localDAO;
    private ObservableList<LocalStockage> locauxData = FXCollections.observableArrayList();
    private FilteredList<LocalStockage> filteredData=new FilteredList<>(FXCollections.observableArrayList());

    @FXML
    public void initialize() {
        // Initialiser le com.example.newprojet.DAO
        localDAO = new LocalStockageDAOImpl();

        // Configurer les colonnes de la table
        colCode.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getCode()));
        colNom.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getNom()));
        colType.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getType()));

        // Charger les données
        loadData();

        // Configurer la recherche
        filteredData = new FilteredList<>(locauxData, p -> true);
        txtSearch.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredData.setPredicate(local -> {
                if (newValue == null || newValue.isEmpty()) {
                    return true;
                }

                String lowerCaseFilter = newValue.toLowerCase();

                if (local.getCode().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                } else if (local.getNom().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                } else if (local.getType().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                }
                return false;
            });
            updateStatusLabel();
        });

        SortedList<LocalStockage> sortedData = new SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(tableLocaux.comparatorProperty());
        tableLocaux.setItems(sortedData);

        // Double-clic pour éditer
        tableLocaux.setRowFactory(tv -> {
            TableRow<LocalStockage> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    handleEdit();
                }
            });
            return row;
        });
    }

    private void loadData() {
        locauxData.clear();
        List<LocalStockage> locaux = localDAO.findAll();
        locauxData.addAll(locaux);
        updateStatusLabel();
    }

    private void updateStatusLabel() {
        lblStatus.setText(filteredData.size() + " local(s) de stockage");
    }

    @FXML
    private void handleNew() {
        LocalStockage local = new LocalStockage();
        boolean okClicked = showEditDialog(local, "Nouveau Local de Stockage");

        if (okClicked) {
            localDAO.create(local);
            loadData();
        }
    }

    @FXML
    private void handleEdit() {
        LocalStockage selectedLocal = tableLocaux.getSelectionModel().getSelectedItem();
        if (selectedLocal != null) {
            boolean okClicked = showEditDialog(selectedLocal, "Modifier Local de Stockage");

            if (okClicked) {
                localDAO.update(selectedLocal);
                loadData();
            }
        } else {
            showAlert(Alert.AlertType.WARNING, "Aucune sélection",
                    "Aucun local sélectionné", "Veuillez sélectionner un local dans la table.");
        }
    }

    @FXML
    private void handleDelete() {
        LocalStockage selectedLocal = tableLocaux.getSelectionModel().getSelectedItem();
        if (selectedLocal != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirmation de suppression");
            alert.setHeaderText("Supprimer le local " + selectedLocal.getNom());
            alert.setContentText("Êtes-vous sûr de vouloir supprimer ce local de stockage ?");

            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                localDAO.delete(selectedLocal);
                loadData();
            }
        } else {
            showAlert(Alert.AlertType.WARNING, "Aucune sélection",
                    "Aucun local sélectionné", "Veuillez sélectionner un local dans la table.");
        }
    }

    @FXML
    private void handleRefresh() {
        loadData();
    }

    private boolean showEditDialog(LocalStockage local, String title) {
        try {
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(getClass().getResource("/com/example/newprojet/LocalStockageEditDialog.fxml"));
            Parent page = loader.load();

            Stage dialogStage = new Stage();
            dialogStage.setTitle(title);
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(tableLocaux.getScene().getWindow());
            Scene scene = new Scene(page);
            dialogStage.setScene(scene);

            LocalStockageEditDialogController controller = loader.getController();
            controller.setDialogStage(dialogStage);
            controller.setLocalStockage(local);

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