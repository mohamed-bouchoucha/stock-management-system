package com.example.newprojet;

import com.example.newprojet.Connect.DatabaseConnection;
import com.example.newprojet.DAO.ArticleDAOImpl;
import com.example.newprojet.DAO.CommandeExterneDAOImpl;
import com.example.newprojet.DAO.CommandeInterneDAOImpl;
import com.example.newprojet.DAO.LocalStockageDAOImpl;
import com.example.newprojet.DAO.FournisseurDAOImpl;
import com.example.newprojet.DAO.ServiceDAOImpl;
import com.example.newprojet.User.Article;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.controlsfx.control.Notifications;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.*;
import java.util.stream.Collectors;

public class DashboardController {

    // Labels
    @FXML public Label lblArticlesAlerte;
    @FXML public Label lblArticlesPerimes;
    @FXML public Label lblArticlesCritiques;
    public TabPane tabPane;
    @FXML private Label lblArticlesCount;
    @FXML private Label lblCommandesCount;
    @FXML private Label lblStockValue;
    @FXML private Label lblFournisseursCount;
    @FXML private Label lblServicesCount;
    @FXML private Label lblLocauxCount;

    // Composants tableau et graphiques
    @FXML private TableView<Article> tableArticlesAlerte;
    @FXML private TableColumn<Article, String> colReference;
    @FXML private TableColumn<Article, String> colDesignation;
    @FXML private TableColumn<Article, Integer> colQuantite;
    @FXML private TableColumn<Article, Integer> colStockMin;
    @FXML private PieChart pieChartCategories;
    @FXML private BarChart<String, Number> barChartStock;

    // DAOs
    private ArticleDAOImpl articleDAO;
    private CommandeExterneDAOImpl commandeExterneDAO;
    private CommandeInterneDAOImpl commandeInterneDAO;
    private LocalStockageDAOImpl localStockageDAO;
    private FournisseurDAOImpl fournisseurDAO;
    private ServiceDAOImpl serviceDAO;

    @FXML
    public void initialize() {
        initializeDAOs();
        setupTableColumns();
        refreshAllData();
        setupAutoRefresh();
        Perime();
        Critique();

        String reqArticlesAlerte =
                "SELECT COUNT(*) FROM article " +
                        "WHERE quantite_stock <= stock_minimal";

        try{ Connection connection = DatabaseConnection.getConnection();

            PreparedStatement pstAlerte = connection.prepareStatement(reqArticlesAlerte);

            // Exécution des requêtes

            ResultSet rsAlerte = pstAlerte.executeQuery();

            // Mise à jour des labels si les résultats sont disponibles


            if (rsAlerte.next()) {
                lblArticlesAlerte.setText(String.valueOf(rsAlerte.getInt(1)));
            }

        } catch (SQLException e) {
            e.printStackTrace(); // Tu peux aussi logger ou afficher un message à l'utilisateur
        }
    }
    private void  Perime(){
        String reqArticlesPerimes =
                "SELECT COUNT(*) AS nb_articles_perimes " +
                        "FROM article " +
                        "WHERE date_peremption IS NOT NULL AND date_peremption < CURRENT_DATE";
        try{
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement pstPerimes = connection.prepareStatement(reqArticlesPerimes);
            ResultSet rsPerimes = pstPerimes.executeQuery();
            if (rsPerimes.next()) {
                lblArticlesPerimes.setText(String.valueOf(rsPerimes.getInt(1)));
            }
        }catch (SQLException e){
            e.getSQLState();
        }
    }
    private void  Critique(){
        String reqArticlesCritiques =
                "SELECT COUNT(*) AS nb_articles_critiqus " +
                        "FROM article " +
                        "WHERE critique=1";
        try{
            Connection connection = DatabaseConnection.getConnection();
            PreparedStatement pstCritiques = connection.prepareStatement(reqArticlesCritiques);
            ResultSet rsCritiques = pstCritiques.executeQuery();
            if (rsCritiques.next()) {
                lblArticlesCritiques.setText(String.valueOf(rsCritiques.getInt(1)));
            }
        }catch (SQLException e){
            e.getSQLState();
        }
    }

    private void initializeDAOs() {
        articleDAO = new ArticleDAOImpl();
        commandeExterneDAO = new CommandeExterneDAOImpl();
        commandeInterneDAO = new CommandeInterneDAOImpl();
        localStockageDAO = new LocalStockageDAOImpl();
        fournisseurDAO = new FournisseurDAOImpl();
        serviceDAO = new ServiceDAOImpl();
    }

    private void setupTableColumns() {
        colReference.setCellValueFactory(cellData -> cellData.getValue().referenceProperty());
        colDesignation.setCellValueFactory(cellData -> cellData.getValue().designationProperty());
        colQuantite.setCellValueFactory(cellData -> cellData.getValue().quantiteStockProperty().asObject());
        colStockMin.setCellValueFactory(cellData -> cellData.getValue().stockMinimalProperty().asObject());
    }

    private void refreshAllData() {
        updateStatistics();
        updateCharts();
        updateAlertsTable();
    }

    private void updateStatistics() {
        lblArticlesCount.setText(String.valueOf(articleDAO.findAll().size()));
        lblCommandesCount.setText(String.valueOf(
                commandeExterneDAO.findAll().size() + commandeInterneDAO.findAll().size()
        ));
        lblStockValue.setText((articleDAO.calculateTotalStockValue()));
        lblFournisseursCount.setText(String.valueOf(fournisseurDAO.findAll().size()));
        lblServicesCount.setText(String.valueOf(serviceDAO.findAll().size()));
        lblLocauxCount.setText(String.valueOf(localStockageDAO.findAll().size()));
    }


    private void updateCharts() {
        updatePieChart();
        updateBarChart();
    }

    private void updatePieChart() {
        Map<String, Long> categories = articleDAO.findAll().stream()
                .collect(Collectors.groupingBy(Article::getCategorie, Collectors.counting()));

        ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();
        categories.forEach((category, count) ->
                pieData.add(new PieChart.Data(category, count))
        );

        pieChartCategories.setData(pieData);
    }

    private void updateBarChart() {
        // Fetch top 10 articles (not 5)
        List<Article> topArticles = articleDAO.findAll().stream()
                .sorted(Comparator.comparingInt(Article::getQuantiteStock).reversed())
                .limit(10) // Match the chart title
                .toList();

        // Clear existing data
        barChartStock.getData().clear();

        // Current Stock Series
        XYChart.Series<String, Number> currentStockSeries = new XYChart.Series<>();
        currentStockSeries.setName("Stock Actuel");

        // Minimal Stock Series (for comparison)
        XYChart.Series<String, Number> minStockSeries = new XYChart.Series<>();
        minStockSeries.setName("Stock Minimal");

        topArticles.forEach(article -> {
            // Use reference instead of designation for brevity
            currentStockSeries.getData().add(
                    new XYChart.Data<>(article.getReference(), article.getQuantiteStock())
            );
            minStockSeries.getData().add(
                    new XYChart.Data<>(article.getReference(), article.getStockMinimal())
            );
        });

        // Add both series to chart
        barChartStock.getData().addAll(currentStockSeries, minStockSeries);
    }

    private void updateAlertsTable() {
        List<Article> alertArticles = articleDAO.findAll().stream()
                .filter(article -> article.getQuantiteStock() <= article.getStockMinimal())
                .collect(Collectors.toList());

        tableArticlesAlerte.setItems(FXCollections.observableArrayList(alertArticles));
    }

    private void setupAutoRefresh() {
        Timer timer = new Timer(true);
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                // We need to run UI updates on the JavaFX Application Thread
                javafx.application.Platform.runLater(() -> {
                    refreshAllData();
                });
            }
        }, 0, 300000); // Actualisation toutes les 5 minutes
    }

    @FXML
    private void loadTab(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent view = loader.load();

            Stage stage = new Stage();
            stage.setScene(new Scene(view));
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Keep the original methods for backward compatibility
    @FXML private void handleRefresh() { refreshAllData(); }
    @FXML private void handleExit() { System.exit(0); }
    @FXML private void handleArticles() { loadTab("/com/example/newprojet/ArticleView.fxml"); }
    @FXML private void handleServices() { loadTab("/com/example/newprojet/ServiceView.fxml"); }
    @FXML private void handleFournisseurs() { loadTab("/com/example/newprojet/FournisseurView.fxml"); }
    @FXML private void handleLocaux() { loadTab("/com/example/newprojet/LocalStockageView.fxml"); }
    @FXML private void handleCommandesInternes() { loadTab("/com/example/newprojet/CommandeInterneView.fxml"); }
    @FXML private void handleCommandesExternes() { loadTab("/com/example/newprojet/CommandeExterneView.fxml"); }
    @FXML
    private void handleInventaire() {
        loadTab("/com/example/newprojet/InventaireView.fxml");
    }
    @FXML
    private void handleAbout() {
        Notifications.create()
                .title("À propos")
                .text("Application de Gestion de Stock\nVersion 2.0\n© 2024 ISIMM")
                .hideAfter(Duration.seconds(5))
                .showInformation();
    }

    private void showNotification(String message) {
        Notifications notification = Notifications.create()
                .title("Erreur")
                .text(message)
                .hideAfter(Duration.seconds(5));

        notification.showError();
    }

}