package com.example.newprojet;


import com.example.newprojet.DAO.ServiceDAOImpl;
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
import com.example.newprojet.User.Service;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class ServiceController {

    @FXML
    private TableView<Service> tableServices;

    @FXML
    private TableColumn<Service, String> colCode;

    @FXML
    private TableColumn<Service, String> colNom;

    @FXML
    private TableColumn<Service, String> colResponsable;


    @FXML
    private TextField txtSearch;

    @FXML
    private Label lblStatus;

    private ServiceDAOImpl serviceDAO;
    private ObservableList<Service> servicesData = FXCollections.observableArrayList();
    private FilteredList<Service> filteredData=new FilteredList<>(FXCollections.observableArrayList());

    @FXML
    public void initialize() {
        // Initialiser le com.example.newprojet.DAO
        serviceDAO = new ServiceDAOImpl();

        // Configurer les colonnes de la table
        colCode.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getCode()));
        colNom.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getNom()));
        colResponsable.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getResponsable()));


        // Charger les données
        loadData();

        // Configurer la recherche
        filteredData = new FilteredList<>(servicesData, p -> true);
        txtSearch.textProperty().addListener((observable, oldValue, newValue) -> {
            filteredData.setPredicate(service -> {
                if (newValue == null || newValue.isEmpty()) {
                    return true;
                }

                String lowerCaseFilter = newValue.toLowerCase();

                if (service.getCode().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                } else if (service.getNom().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                } else if (service.getResponsable().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                }
                return false;
            });
            updateStatusLabel();
        });

        SortedList<Service> sortedData = new SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(tableServices.comparatorProperty());
        tableServices.setItems(sortedData);

        // Double-clic pour éditer
        tableServices.setRowFactory(tv -> {
            TableRow<Service> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    handleEdit();
                }
            });
            return row;
        });
    }

    private void loadData() {
        servicesData.clear();
        List<Service> services = serviceDAO.findAll();
        servicesData.addAll(services);
        updateStatusLabel();
    }

    private void updateStatusLabel() {
        lblStatus.setText(filteredData.size() + " service(s)");
    }

    @FXML
    private void handleNew() {
        Service service = new Service();
        boolean okClicked = showEditDialog(service, "Nouveau Service");

        if (okClicked) {
            serviceDAO.create(service);
            loadData();
        }
    }

    @FXML
    private void handleEdit() {
        Service selectedService = tableServices.getSelectionModel().getSelectedItem();
        if (selectedService != null) {
            boolean okClicked = showEditDialog(selectedService, "Modifier Service");

            if (okClicked) {
                serviceDAO.update(selectedService);
                loadData();
            }
        } else {
            showAlert(Alert.AlertType.WARNING, "Aucune sélection",
                    "Aucun service sélectionné", "Veuillez sélectionner un service dans la table.");
        }
    }

    @FXML
    private void handleDelete() {
        Service selectedService = tableServices.getSelectionModel().getSelectedItem();
        if (selectedService != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirmation de suppression");
            alert.setHeaderText("Supprimer le service " + selectedService.getNom());
            alert.setContentText("Êtes-vous sûr de vouloir supprimer ce service ?");

            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                serviceDAO.delete(selectedService);
                loadData();
            }
        } else {
            showAlert(Alert.AlertType.WARNING, "Aucune sélection",
                    "Aucun service sélectionné", "Veuillez sélectionner un service dans la table.");
        }
    }

    @FXML
    private void handleRefresh() {
        loadData();
    }

    private boolean showEditDialog(Service service, String title) {
        try {
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(getClass().getResource("/com/example/newprojet/ServiceEditDialog.fxml"));
            Parent page = loader.load();

            Stage dialogStage = new Stage();
            dialogStage.setTitle(title);
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(tableServices.getScene().getWindow());
            Scene scene = new Scene(page);
            dialogStage.setScene(scene);

            ServiceEditDialogController controller = loader.getController();
            controller.setDialogStage(dialogStage);
            controller.setService(service);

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