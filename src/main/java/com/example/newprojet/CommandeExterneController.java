package com.example.newprojet;


import com.example.newprojet.DAO.CommandeExterneDAOImpl;
import com.example.newprojet.DAO.FournisseurDAOImpl;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import javafx.beans.property.SimpleDoubleProperty;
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
import com.example.newprojet.User.CommandeExterne;
import com.example.newprojet.User.Fournisseur;
import com.example.newprojet.User.LigneCommandeExterne;

import java.awt.*;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class CommandeExterneController {

    @FXML
    private TableView<CommandeExterne> tableCommandes;

    @FXML
    private TableColumn<CommandeExterne, String> colNumero;

    @FXML
    private TableColumn<CommandeExterne, String> colDate;

    @FXML
    private TableColumn<CommandeExterne, String> colFournisseur;

    @FXML
    private TableColumn<CommandeExterne, String> colEtat;

    @FXML
    private TableColumn<CommandeExterne, Integer> colNbArticles;

    @FXML
    private TableColumn<CommandeExterne, Double> colTotal;

    @FXML
    private TextField txtSearch;

    @FXML
    private ComboBox<String> cboEtat;

    @FXML
    private Label lblStatus;

    private CommandeExterneDAOImpl commandeDAO;
    private FournisseurDAOImpl fournisseurDAO;
    private ObservableList<CommandeExterne> commandesData = FXCollections.observableArrayList();
    private FilteredList<CommandeExterne> filteredData=new FilteredList<>(FXCollections.observableArrayList());

    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private final NumberFormat currencyFormatter = NumberFormat.getCurrencyInstance(Locale.FRANCE);

    @FXML
    public void initialize() {
        // Initialiser les DAOs
        commandeDAO = new CommandeExterneDAOImpl();
        fournisseurDAO = new FournisseurDAOImpl();

        // Configurer les colonnes de la table
        colNumero.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getNumero()));
        colDate.setCellValueFactory(cellData -> {
            LocalDate date = cellData.getValue().getDateCommande();
            return new SimpleStringProperty(date != null ? dateFormatter.format(date) : "");
        });
        colFournisseur.setCellValueFactory(cellData -> {
            Fournisseur fournisseur = cellData.getValue().getFournisseur();
            return new SimpleStringProperty(fournisseur != null ? fournisseur.getNom() : "");
        });
        colEtat.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getEtat()));
        colNbArticles.setCellValueFactory(cellData -> new SimpleIntegerProperty(
                cellData.getValue().getLignes() != null ?
                        cellData.getValue().getLignes().size() : 0).asObject());
        colTotal.setCellValueFactory(cellData -> {
            double total = 0;
            if (cellData.getValue().getLignes() != null) {
                for (LigneCommandeExterne ligne : cellData.getValue().getLignes()) {
                    total += ligne.getQuantite() * ligne.getPrixUnitaire();
                }
            }
            return new SimpleDoubleProperty(total).asObject();
        });

        // Formater la colonne de total
        colTotal.setCellFactory(tc -> new TableCell<CommandeExterne, Double>() {
            @Override
            protected void updateItem(Double price, boolean empty) {
                super.updateItem(price, empty);
                if (empty) {
                    setText(null);
                } else {
                    setText(currencyFormatter.format(price));
                }
            }
        });

        // Configurer le filtre par état
        cboEtat.setItems(FXCollections.observableArrayList(
                "Tous", "EN_ATTENTE", "VALIDEE", "RECEPTIONNEE", "ANNULEE"));
        cboEtat.getSelectionModel().selectFirst();

        cboEtat.valueProperty().addListener((observable, oldValue, newValue) -> {
            updateFilter();
        });

        // Charger les données
        loadData();

        // Configurer la recherche
        filteredData = new FilteredList<>(commandesData, p -> true);
        txtSearch.textProperty().addListener((observable, oldValue, newValue) -> {
            updateFilter();
        });

        SortedList<CommandeExterne> sortedData = new SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(tableCommandes.comparatorProperty());
        tableCommandes.setItems(sortedData);

        // Double-clic pour voir les détails
        tableCommandes.setRowFactory(tv -> {
            TableRow<CommandeExterne> row = new TableRow<>();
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
            boolean matchesSearch = true;
            if (txtSearch.getText() != null && !txtSearch.getText().isEmpty()) {
                String lowerCaseFilter = txtSearch.getText().toLowerCase();

                if (commande.getNumero().toLowerCase().contains(lowerCaseFilter)) {
                    matchesSearch = true;
                } else if (commande.getFournisseur() != null &&
                        commande.getFournisseur().getNom().toLowerCase().contains(lowerCaseFilter)) {
                    matchesSearch = true;
                } else {
                    matchesSearch = false;
                }
            }

            // Filtrer par état
            boolean matchesEtat = true;
            if (cboEtat.getValue() != null && !cboEtat.getValue().equals("Tous")) {
                matchesEtat = commande.getEtat().equals(cboEtat.getValue());
            }

            return matchesSearch && matchesEtat;
        });

        updateStatusLabel();
    }

    private void loadData() {
        commandesData.clear();
        List<CommandeExterne> commandes = commandeDAO.findAll();
        commandesData.addAll(commandes);
        updateStatusLabel();
    }

    private void updateStatusLabel() {
        lblStatus.setText(filteredData.size() + " commande(s)");
    }

    @FXML
    private void handleNew() {
        CommandeExterne commande = new CommandeExterne();
        commande.setDateCommande(LocalDate.now());
        commande.setEtat("EN_ATTENTE");

        boolean okClicked = showEditDialog(commande, "Nouvelle Commande Externe");

        if (okClicked) {
            commandeDAO.create(commande);
            loadData();
        }
    }

    @FXML
    private void handleDetails() {
        CommandeExterne selectedCommande = tableCommandes.getSelectionModel().getSelectedItem();
        if (selectedCommande != null) {
            showDetailsDialog(selectedCommande);
        } else {
            showAlert(Alert.AlertType.WARNING, "Aucune sélection",
                    "Aucune commande sélectionnée", "Veuillez sélectionner une commande dans la table.");
        }
    }

    @FXML
    private void handleValider() {
        CommandeExterne selectedCommande = tableCommandes.getSelectionModel().getSelectedItem();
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
    private void handleReceptionner() {
        CommandeExterne selectedCommande = tableCommandes.getSelectionModel().getSelectedItem();
        if (selectedCommande != null) {
            if ("VALIDEE".equals(selectedCommande.getEtat())) {
                Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                alert.setTitle("Confirmation de réception");
                alert.setHeaderText("Réceptionner la commande " + selectedCommande.getNumero());
                alert.setContentText("Êtes-vous sûr de vouloir marquer cette commande comme réceptionnée ?");

                Optional<ButtonType> result = alert.showAndWait();
                if (result.isPresent() && result.get() == ButtonType.OK) {
                    selectedCommande.setEtat("RECEPTIONNEE");
                    commandeDAO.update(selectedCommande);
                    loadData();
                }
            } else {
                showAlert(Alert.AlertType.WARNING, "Action impossible",
                        "Réception impossible", "Seules les commandes validées peuvent être réceptionnées.");
            }
        } else {
            showAlert(Alert.AlertType.WARNING, "Aucune sélection",
                    "Aucune commande sélectionnée", "Veuillez sélectionner une commande dans la table.");
        }
    }

    @FXML
    private void handleAnnuler() {
        CommandeExterne selectedCommande = tableCommandes.getSelectionModel().getSelectedItem();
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

    private boolean showEditDialog(CommandeExterne commande, String title) {
        try {
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(getClass().getResource("/com/example/newprojet/CommandeExterneEditDialog.fxml"));
            Parent page = loader.load();

            Stage dialogStage = new Stage();
            dialogStage.setTitle(title);
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(tableCommandes.getScene().getWindow());
            Scene scene = new Scene(page);
            dialogStage.setScene(scene);

            CommandeExterneEditDialogController controller = loader.getController();
            controller.setDialogStage(dialogStage);
            controller.setCommandeExterne(commande);
            controller.setFournisseurDAO(fournisseurDAO);

            dialogStage.showAndWait();

            return controller.isOkClicked();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Erreur",
                    "Erreur lors de l'ouverture de la fenêtre", e.getMessage());
            return false;
        }
    }

    private void showDetailsDialog(CommandeExterne commande) {
        try {
            FXMLLoader loader = new FXMLLoader();
            loader.setLocation(getClass().getResource("/com/example/newprojet/CommandeExterneDetailsDialog.fxml"));
            Parent page = loader.load();

            Stage dialogStage = new Stage();
            dialogStage.setTitle("Détails de la Commande " + commande.getNumero());
            dialogStage.initModality(Modality.WINDOW_MODAL);
            dialogStage.initOwner(tableCommandes.getScene().getWindow());
            Scene scene = new Scene(page);
            dialogStage.setScene(scene);

            CommandeExterneDetailsDialogController controller = loader.getController();
            controller.setDialogStage(dialogStage);
            controller.setCommandeExterne(commande);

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

    @FXML
    private void handleExportPDF(ActionEvent event) {
        if (tableCommandes.getItems().isEmpty()) {
            AlertUtils.showWarningAlert("Aucune donnée", "Aucune commande à exporter");
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Exporter les commandes externes");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("PDF Files", "*.pdf")
        );

        File file = fileChooser.showSaveDialog(tableCommandes.getScene().getWindow());
        if (file != null) {
            try {
                generatePDFReport(file);
                AlertUtils.showInfoAlert("Succès", "PDF généré avec succès");
                Desktop.getDesktop().open(file);
            } catch (Exception e) {
                AlertUtils.showErrorAlert("Erreur", "Erreur lors de la génération: " + e.getMessage());
            }
        }
    }

    private void generatePDFReport(File file) throws Exception {
        Document document = new Document();
        PdfWriter.getInstance(document, new FileOutputStream(file));
        document.open();

        // En-tête
        Paragraph title = new Paragraph("Commandes Externes", FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18));
        title.setAlignment(Element.ALIGN_CENTER);
        document.add(title);

        // Métadonnées
        Paragraph meta = new Paragraph();
        meta.add("Date du rapport: " + LocalDate.now() + "\n");
        meta.add("Nombre de commandes: " + tableCommandes.getItems().size() + "\n\n");
        document.add(meta);

        // Tableau principal
        PdfPTable table = new PdfPTable(6);
        table.setWidthPercentage(100);

        // En-têtes
        String[] headers = {"Numéro", "Date", "Fournisseur", "État", "Articles", "Total"};
        for (String header : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(header));
            cell.setBackgroundColor(BaseColor.LIGHT_GRAY);
            table.addCell(String.valueOf(cell));
        }

        // Données
        for (CommandeExterne cmd : tableCommandes.getItems()) {
            table.addCell(cmd.getNumero());
            table.addCell(cmd.getDateCommande().toString());
            table.addCell(cmd.getFournisseur().getNom());
            table.addCell(cmd.getEtat());
            table.addCell(String.valueOf(cmd.getNbArticles()));
            table.addCell(String.format("%.2f Dt", cmd.getTotal()));

            // Détails des lignes
            addLignesDetails(document, cmd);
        }

        document.add(table);
        document.close();
    }

    private void addLignesDetails(Document document, CommandeExterne cmd) throws DocumentException {
        if (cmd.getLignes().isEmpty()) return;

        Paragraph subTitle = new Paragraph("Détails commande " + cmd.getNumero(),
                FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12));
        subTitle.setSpacingBefore(10f);
        document.add(subTitle);

        PdfPTable detailsTable = new PdfPTable(4);
        detailsTable.setWidthPercentage(100);

        String[] detailHeaders = {"Article", "Référence", "Quantité", "Prix unitaire"};
        for (String header : detailHeaders) {
            detailsTable.addCell(new Phrase(header));
        }

        for (LigneCommandeExterne ligne : cmd.getLignes()) {
            detailsTable.addCell(ligne.getArticle().getDesignation());
            detailsTable.addCell(ligne.getArticle().getReference());
            detailsTable.addCell(String.valueOf(ligne.getQuantite()));
            detailsTable.addCell(String.format("%.2f Dt", ligne.getPrixUnitaire()));
        }

        document.add(detailsTable);
    }
}