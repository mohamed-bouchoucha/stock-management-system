package com.example.newprojet.DAO;

import com.example.newprojet.Connect.DatabaseConnection;
import com.example.newprojet.User.Article;
import com.example.newprojet.User.LocalStockage;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.ObservableMap;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LocalStockageDAOImpl  {
    
    private Connection connection;
    private ArticleDAOImpl articleDAO;
    
    public LocalStockageDAOImpl() {
        this.connection = com.example.newprojet.Connect.DatabaseConnection.getConnection();
        this.articleDAO = new ArticleDAOImpl();
    }

    public static LocalStockage getCodeLocal(String code) {
        String sql = "SELECT * FROM local_stockage WHERE code = ?";
        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setString(1, code);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new LocalStockage(
                            rs.getString("code"),
                            rs.getString("nom"),
                            rs.getString("type")
                    );
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public ObservableList<String> getAllNomsLocaux() {
        ObservableList<String> nomsLocaux = FXCollections.observableArrayList();
        String sql = "SELECT nom FROM local_stockage ORDER BY nom";

        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                nomsLocaux.add(rs.getString("nom"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return nomsLocaux;
    }


    public LocalStockage create(LocalStockage local) {
        String sql = "INSERT INTO local_stockage (code, nom, type) VALUES (?, ?, ?)";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, local.getCode());
            stmt.setString(2, local.getNom());
            stmt.setString(3, local.getType());
            
            stmt.executeUpdate();
            
            // Ajouter les articles dans la table de liaison
            if (local.getArticles() != null && !local.getArticles().isEmpty()) {
                saveArticlesInLocal(local);
            }
            
            return local;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }
    

    public LocalStockage update(LocalStockage local) {
        String sql = "UPDATE local_stockage SET nom = ?, type = ? WHERE code = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, local.getNom());
            stmt.setString(2, local.getType());
            stmt.setString(3, local.getCode());
            
            stmt.executeUpdate();
            
            // Mettre à jour les articles dans la table de liaison
            // D'abord supprimer les anciennes associations
            String deleteSql = "DELETE FROM local_article WHERE code_local = ?";
            try (PreparedStatement deleteStmt = connection.prepareStatement(deleteSql)) {
                deleteStmt.setString(1, local.getCode());
                deleteStmt.executeUpdate();
            }
            
            // Puis ajouter les nouvelles
            if (local.getArticles() != null && !local.getArticles().isEmpty()) {
                saveArticlesInLocal(local);
            }
            
            return local;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }
    

    public void delete(LocalStockage local) {
        // D'abord supprimer les associations avec les articles
        String deleteAssocSql = "DELETE FROM local_article WHERE code_local = ?";
        try (PreparedStatement stmt = connection.prepareStatement(deleteAssocSql)) {
            stmt.setString(1, local.getCode());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        // Puis supprimer le local
        String sql = "DELETE FROM local_stockage WHERE code = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, local.getCode());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    

    public LocalStockage findById(String code) {
        String sql = "SELECT * FROM local_stockage WHERE code = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, code);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    LocalStockage local = mapResultSetToLocalStockage(rs);
                    loadArticlesForLocal(local);
                    return local;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return null;
    }
    

    public List<LocalStockage> findAll() {
        List<LocalStockage> locaux = new ArrayList<>();
        String sql = "SELECT * FROM local_stockage";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                LocalStockage local = mapResultSetToLocalStockage(rs);
                loadArticlesForLocal(local);
                locaux.add(local);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return locaux;
    }
    

    public List<LocalStockage> findByType(String type) {
        List<LocalStockage> locaux = new ArrayList<>();
        String sql = "SELECT * FROM local_stockage WHERE type = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, type);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    LocalStockage local = mapResultSetToLocalStockage(rs);
                    loadArticlesForLocal(local);
                    locaux.add(local);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return locaux;
    }
    

    public List<LocalStockage> findByNom(String nom) {
        List<LocalStockage> locaux = new ArrayList<>();
        String sql = "SELECT * FROM local_stockage WHERE nom LIKE ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, "%" + nom + "%");
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    LocalStockage local = mapResultSetToLocalStockage(rs);
                    loadArticlesForLocal(local);
                    locaux.add(local);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return locaux;
    }
    
    private LocalStockage mapResultSetToLocalStockage(ResultSet rs) throws SQLException {
        LocalStockage local = new LocalStockage();
        local.setCode(rs.getString("code"));
        local.setNom(rs.getString("nom"));
        local.setType(rs.getString("type"));
        return local;
    }

    private void loadArticlesForLocal(LocalStockage local) {
        ObservableMap<Article, Integer> articles = FXCollections.observableHashMap();
        String sql = "SELECT reference_article, quantite FROM local_article WHERE code_local = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, local.getCode());

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    String refArticle = rs.getString("reference_article");
                    int quantite = rs.getInt("quantite");

                    Article article = articleDAO.findById(refArticle);
                    if (article != null) {
                        articles.put(article, quantite);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        local.setArticles(articles); // Plus besoin de cast
    }
    
    private void saveArticlesInLocal(LocalStockage local) {
        String sql = "INSERT INTO local_article (code_local, reference_article, quantite) VALUES (?, ?, ?)";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            for (Map.Entry<Article, Integer> entry : local.getArticles().entrySet()) {
                stmt.setString(1, local.getCode());
                stmt.setString(2, entry.getKey().getReference());
                stmt.setInt(3, entry.getValue());
                stmt.addBatch();
            }
            stmt.executeBatch();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}