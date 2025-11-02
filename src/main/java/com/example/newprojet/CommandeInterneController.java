package com.example.newprojet;


import com.example.newprojet.DAO.CommandeInterneDAOImpl;
import com.example.newprojet.DAO.LocalStockageDAOImpl;
import com.example.newprojet.DAO.ServiceDAOImpl;
import com.example.newprojet.User.LigneCommandeInterne;
import com.itextpdf.text.*;
import com.itextpdf.text.Font;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import com.example.newprojet.User.CommandeInterne;
import com.example.newprojet.User.Service;

import java.awt.*;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public class CommandeInterneController {

    public TableColumn collocal;
    @FXML
    private TableView<CommandeInterne> tableCommandes;

    @FXML
    private TableColumn<CommandeInterne, String> colNumero;

    @FXML
    private TableColumn<CommandeInterne, String> colDate;

    @FXML
    private TableColumn<CommandeInterne, String> colService;


    @FXML
    private TableColumn<CommandeInterne, String> colEtat;

    @FXML
    private TableColumn<CommandeInterne, Integer> colNbArticles;

    @FXML
    private TextField txtSearch;

    @FXML
    private ComboBox<String> cboEtat;

    @FXML
    private Label lblStatus;

    private CommandeInterneDAOImpl commandeDAO;
    private ServiceDAOImpl serviceDAO;
    private final ObservableList<CommandeInterne> commandesData = FXCollections.observableArrayList();
    private FilteredList<CommandeInterne> filteredData=new FilteredList<>(FXCollections.observableArrayList());

    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML
    public void initialize() {
        // Initialiser les DAOs
        commandeDAO = new CommandeInterneDAOImpl();
        serviceDAO = new ServiceDAOImpl();

        // Configurer les colonnes de la table
        colNumero.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getNumero()));
        colDate.setCellValueFactory(cellData -> {
            LocalDate date = cellData.getValue().getDateCommande();
            return new SimpleStringProperty(date != null ? dateFormatter.format(date) : "");
        });
        colService.setCellValueFactory(cellData -> {
            Service service = cellData.getValue().getService();
            return new SimpleStringProperty(service != null ? service.getNom() : "");
        });

        colEtat.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getEtat()));
        colNbArticles.setCellValueFactory(cellData -> new SimpleIntegerProperty(
                cellData.getValue().getLignes() != null ?
                        cellData.getValue().getLignes().size() : 0).asObject());

        // Configurer le filtre par état
        cboEtat.setItems(FXCollections.observableArrayList(
                "Tous", "EN_ATTENTE", "VALIDEE", "LIVREE", "ANNULEE"));
        cboEtat.getSelectionModel().selectFirst();

        cboEtat.valueProperty().addListener((observable, oldValue, newValue) -> updateFilter());

        // Charger les données
        loadData();

        // Configurer la recherche
        filteredData = new FilteredList<>(commandesData, p -> true);
        txtSearch.textProperty().addListener((observable, oldValue, newValue) -> updateFilter());

        SortedList<CommandeInterne> sortedData = new SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(tableCommandes.comparatorProperty());
        tableCommandes.setItems(sortedData);

        // Double-clic pour voir les détails
        tableCommandes.setRowFactory(tv -> {
            TableRow<CommandeInterne> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    handleDetails();
                }
            });
            return row;
        });
    }

    private void updateFilter() {
        filteredData.setPredicate(commande -> {
            // Si le texte de recherche est vide et l'état est "Tous", afficher tout
            if ((txtSearch.getText() == null || txtSearch.getText().isEmpty()) &&
                    (cboEtat.getValue() == null || cboEtat.getValue().equals("Tous"))) {
                return true;
            }

            // Filtrer par texte de recherche
            boolean matchesSearch = isMatchesSearch(commande);

            // Filtrer par état
            boolean matchesEtat = true;
            if (cboEtat.getValue() != null && !cboEtat.getValue().equals("Tous")) {
                matchesEtat = commande.getEtat().equals(cboEtat.getValue());
            }

            return matchesSearch && matchesEtat;
        });

        updateStatusLabel();
    }

    private boolean isMatchesSearch(CommandeInterne commande) {
        boolean matchesSearch = true;
        if (txtSearch.getText() != null && !txtSearch.getText().isEmpty()) {
            String lowerCaseFilter = txtSearch.getText().toLowerCase();

            if (commande.getNumero().toLowerCase().contains(lowerCaseFilter)) {
                matchesSearch = true;
            }
            else matchesSearch = commande.getService() != null &&
                    commande.getService().getNom().toLowerCase().contains(lowerCaseFilter);
        }
        return matchesSearch;
    }

    private void loadData() {
        commandesData.clear();
        List<CommandeInterne> commandes = commandeDAO.findAll();
        commandesData.addAll(commandes);
        updateStatusLabel();
    }

    private void updateStatusLabel() {
        lblStatus.setText(filteredData.size() + " commande(s)");
    }

    @FXML
    private void handleNew() {
        CommandeInterne commande = new CommandeInterne();
        commande.setDateCommande(LocalDate.now());
        commande.setEtat("EN_ATTENTE");

        boolean okClicked = showEditDialog(commande);

        if (okClicked) {
            commandeDAO.create(commande);
            loadData();
        }
    }

    @FXML
    private void handleDetails() {
        CommandeInterne selectedCommande = tableCommandes.getSelectionModel().getSelectedItem();
        if (selectedCommande != null) {
            showDetailsDialog(selectedCommande);
        } else {
            showAlert(Alert.AlertType.WARNING, "Aucune sélection",
                    "Aucune commande sélectionnée", "Veuillez sélectionner une commande dans la table.");
        }
    }

    @FXML
    private void handleValider() {
        CommandeInterne selectedCommande = tableCommandes.getSelectionModel().getSelectedItem();
        if (selectedCommande != null) {
            if ("EN_ATTENTE".equals(selectedCommande.getEtat())) {
                Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                alert.setTitle("Confirmation de validation");
                alert.setHeaderText("Valider la commande " + selectedCommande.getNumero());
                alert.setContentText("Êtes-vous sûr de vouloir valider cette commande ?");

                Optional<ButtonType> result = alert.showAndWait();
                if (result.isPresent() && result.get() == ButtonType.OK) {
                    selectedCommande.setEtat("VALIDEE");
                    commandeDAO.update(selectedCommande);
                    loadData();
                }
            } else {
                showAlert(Alert.AlertType.WARNING, "Action impossible",
                        "Validation impossible", "Seules les commandes en attente peuvent être validées.");
            }
        } else {
            showAlert(Alert.AlertType.WARNING, "Aucune sélection",
                    "Aucune commande sélectionnée", "Veuillez sélectionner une commande dans la table.");
        }
    }

    @FXML
    private void handleAnnuler() {
        CommandeInterne selectedCommande = tableCommandes.getSelectionModel().getSelectedItem();
        if (selectedCommande != null) {
            if ("EN_ATTENTE".equals(selectedCommande.getEtat()) || "VALIDEE".equals(selectedCommande.getEtat())) {
                Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                alert.setTitle("Confirmation d'annulation");
                alert.setHeaderText("Annuler la commande " + selectedCommande.getNumero());
                alert.setContentText("Êtes-vous sûr de vouloir annuler cette commande ?");

                Optional<ButtonType> result = alert.showAndWait();
                if (result.isPresent() && result.get() == ButtonType.OK) {
                    selectedCommande.setEtat("ANNULEE");
                    commandeDAO.update(selectedCommande);
                    loadData();
                }
            } else {
                showAlert(Alert.AlertType.WARNING, "Action impossible",
                        "Annulation impossible", "Seules les commandes en attente ou validées peuvent être annulées.");
            }
        } else {
            showAlert(Alert.AlertType.WARNING, "Aucune sélection",
                    "Aucune commande sélectionnée", "Veuillez sélectionner une commande dans la table.");
        }
    }

    @FXML
    private void handleRefresh() {
        loadData();
    }

    private boolean showEditDialog(CommandeInterne commande) {
        try {
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(getClass().getResource("/com/example/newprojet/CommandeInterneEditDialog.fxml"));
            Parent page = loader.load();

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Nouvelle Commande Interne");
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(tableCommandes.getScene().getWindow());
            Scene scene = new Scene(page);
            dialogStage.setScene(scene);

            CommandeInterneEditDialogController controller = loader.getController();
            controller.setDialogStage(dialogStage);
            controller.setCommandeInterne(commande);
            controller.setServiceDAO(serviceDAO);

            // AJOUTEZ CETTE LIGNE ICI
            controller.setLocalStockageDAO(new LocalStockageDAOImpl()); // <-- Injection du DAO des locaux

            dialogStage.showAndWait();

            return controller.isOkClicked();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Erreur",
                    "Erreur lors de l'ouverture de la fenêtre", e.getMessage());
            return false;
        }
    }

    private void showDetailsDialog(CommandeInterne commande) {
        try {
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(getClass().getResource("/com/example/newprojet/CommandeInterneDetailsDialog.fxml"));
            Parent page = loader.load();

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Détails de la Commande " + commande.getNumero());
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(tableCommandes.getScene().getWindow());
            Scene scene = new Scene(page);
            dialogStage.setScene(scene);

            CommandeInterneDetailsDialogController controller = loader.getController();
            controller.setDialogStage(dialogStage);
            controller.setCommandeInterne(commande);

            dialogStage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Erreur",
                    "Erreur lors de l'ouverture de la fenêtre", e.getMessage());
        }
    }

    private void showAlert(Alert.AlertType type, String title, String header, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }

    // Dans CommandeInterneController.java
    @FXML
    private void handleExportPDF(ActionEvent event) {
        // Vérifier s'il y a des données à exporter
        if (tableCommandes.getItems().isEmpty()) {
            AlertUtils.showWarningAlert("Aucune donnée", "Aucune commande à exporter.");
            return;
        }

        // Configuration du sélecteur de fichier
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Exporter les commandes en PDF");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Fichiers PDF", "*.pdf")
        );

        // Nom de fichier par défaut
        String defaultName = "commandes_internes_" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        fileChooser.setInitialFileName(defaultName + ".pdf");

        // Afficher la boîte de dialogue
        File file = fileChooser.showSaveDialog(tableCommandes.getScene().getWindow());
        if (file == null) return;

        try {
            // Génération du PDF
            genererPDFCommandes(file);

            // Confirmation
            AlertUtils.showInfoAlert("Export réussi",
                    "Fichier exporté :\n" + file.getAbsolutePath());

            // Ouvrir le PDF
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(file);
            }
        } catch (Exception e) {
            AlertUtils.showErrorAlert("Erreur d'export",
                    "Échec de l'exportation : " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void genererPDFCommandes(File file) throws Exception {
        Document document = new Document();
        PdfWriter.getInstance(document, new FileOutputStream(file));
        document.open();

        // Style personnalisé
        Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);

        // Titre principal
        Paragraph title = new Paragraph("Rapport des Commandes Internes", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        document.add(title);

        // Métadonnées
        Paragraph meta = new Paragraph();
        meta.add("Date de génération : " + LocalDate.now() + "\n");
        meta.add("Nombre de commandes : " + tableCommandes.getItems().size() + "\n\n");
        document.add(meta);

        // Tableau principal
        PdfPTable mainTable = new PdfPTable(5);
        mainTable.setWidthPercentage(100);
        mainTable.setSpacingBefore(10f);

        // En-têtes
        Stream.of("Numéro", "Date", "Service", "État", "Nb Articles")
                .forEach(header -> {
                    PdfPCell cell = new PdfPCell(new Phrase(header, headerFont));
                    cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
                    mainTable.addCell(cell);
                });

        // Données des commandes
        for (CommandeInterne commande : tableCommandes.getItems()) {
            mainTable.addCell(commande.getNumero());
            mainTable.addCell(commande.getDateCommande().toString());
            mainTable.addCell(commande.getService().getNom());
            mainTable.addCell(commande.getEtat());
            mainTable.addCell(String.valueOf(commande.getNbArticles()));

            // Ajouter les lignes de commande détaillées
            addLignesDetails(document, commande);
        }

        document.add(mainTable);
        document.close();
    }

    private void addLignesDetails(Document document, CommandeInterne commande) throws DocumentException {
        if (commande.getLignes().isEmpty()) return;

        // Sous-titre
        Paragraph subTitle = new Paragraph(
                "Détails de la commande " + commande.getNumero(),
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12)
        );
        subTitle.setSpacingBefore(15f);
        document.add(subTitle);

        // Tableau des lignes
        PdfPTable detailsTable = new PdfPTable(4);
        detailsTable.setWidthPercentage(100);
        detailsTable.setSpacingBefore(5f);

        // En-têtes détaillés
        Stream.of("Article", "Référence", "Quantité", "Local")
                .forEach(header -> {
                    PdfPCell cell = new PdfPCell(new Phrase(header));
                    cell.setBackgroundColor(new BaseColor(220, 220, 220));
                    detailsTable.addCell(cell);
                });

        // Lignes détaillées
        for (LigneCommandeInterne ligne : commande.getLignes()) {
            detailsTable.addCell(ligne.getArticle().getDesignation());
            detailsTable.addCell(ligne.getArticle().getReference());
            detailsTable.addCell(String.valueOf(ligne.getQuantite()));
            detailsTable.addCell(commande.getCodeLocal());
        }

        document.add(detailsTable);
    }


}