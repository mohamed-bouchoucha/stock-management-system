package com.example.newprojet.DAO;


import com.example.newprojet.User.Article;
import com.example.newprojet.Connect.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ArticleDAOImpl  {
    
    private Connection connection;
    
    public ArticleDAOImpl() {
        this.connection = DatabaseConnection.getConnection();
    }
    

    public Article create(Article article) {
        String sql = "INSERT INTO article (reference, designation, consommable, categorie, prix, " +
                "quantite_stock, stock_minimal, date_peremption, critique) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, article.getReference());
            stmt.setString(2, article.getDesignation());
            stmt.setBoolean(3, article.isConsommable());
            stmt.setString(4, article.getCategorie());
            stmt.setDouble(5, article.getPrix());
            stmt.setInt(6, article.getQuantiteStock());
            stmt.setInt(7, article.getStockMinimal());
            
            if (article.getDatePeremption() != null) {
                stmt.setDate(8, Date.valueOf(article.getDatePeremption()));
            } else {
                stmt.setNull(8, Types.DATE);
            }
            
            stmt.setBoolean(9, article.isCritique());
            
            stmt.executeUpdate();
            return article;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }
    

    public Article update(Article article) {
        String sql = "UPDATE article SET designation = ?, consommable = ?, categorie = ?, " +
                "prix = ?, quantite_stock = ?, stock_minimal = ?, date_peremption = ?, critique = ? " +
                "WHERE reference = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, article.getDesignation());
            stmt.setBoolean(2, article.isConsommable());
            stmt.setString(3, article.getCategorie());
            stmt.setDouble(4, article.getPrix());
            stmt.setInt(5, article.getQuantiteStock());
            stmt.setInt(6, article.getStockMinimal());
            
            if (article.getDatePeremption() != null) {
                stmt.setDate(7, Date.valueOf(article.getDatePeremption()));
            } else {
                stmt.setNull(7, Types.DATE);
            }
            
            stmt.setBoolean(8, article.isCritique());
            stmt.setString(9, article.getReference());
            
            stmt.executeUpdate();
            return article;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }
    

    public void delete(Article article) {
        String sql = "DELETE FROM article WHERE reference = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, article.getReference());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    

    public Article findById(String reference) {
        String sql = "SELECT * FROM article WHERE reference = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, reference);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToArticle(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return null;
    }
    
    public List<Article> findAll() {
        List<Article> articles = new ArrayList<>();
        String sql = "SELECT * FROM article";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                articles.add(mapResultSetToArticle(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return articles;
    }
    

    public List<Article> findByCategorie(String categorie) {
        List<Article> articles = new ArrayList<>();
        String sql = "SELECT * FROM article WHERE categorie = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, categorie);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    articles.add(mapResultSetToArticle(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return articles;
    }
    

    public List<Article> findConsommables() {
        List<Article> articles = new ArrayList<>();
        String sql = "SELECT * FROM article WHERE consommable = true";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                articles.add(mapResultSetToArticle(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return articles;
    }
    

    public List<Article> findDurables() {
        List<Article> articles = new ArrayList<>();
        String sql = "SELECT * FROM article WHERE consommable = false";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                articles.add(mapResultSetToArticle(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return articles;
    }
    

    public List<Article> findEnAlerte() {
        List<Article> articles = new ArrayList<>();
        String sql = "SELECT * FROM article WHERE quantite_stock <= stock_minimal";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                articles.add(mapResultSetToArticle(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return articles;
    }
    

    public List<Article> findEnAlertePeremption() {
        List<Article> articles = new ArrayList<>();
        LocalDate dateAlerte = LocalDate.now().plusMonths(1); // Alerte 1 mois avant péremption
        String sql = "SELECT * FROM article WHERE date_peremption IS NOT NULL AND date_peremption <= ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setDate(1, Date.valueOf(dateAlerte));
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    articles.add(mapResultSetToArticle(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return articles;
    }
    

    public List<Article> findCritiques() {
        List<Article> articles = new ArrayList<>();
        String sql = "SELECT * FROM article WHERE critique = true";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                articles.add(mapResultSetToArticle(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return articles;
    }
    
    private Article mapResultSetToArticle(ResultSet rs) throws SQLException {
        Article article = new Article();
        article.setReference(rs.getString("reference"));
        article.setDesignation(rs.getString("designation"));
        article.setConsommable(rs.getBoolean("consommable"));
        article.setCategorie(rs.getString("categorie"));
        article.setPrix(rs.getDouble("prix"));
        article.setQuantiteStock(rs.getInt("quantite_stock"));
        article.setStockMinimal(rs.getInt("stock_minimal"));
        
        Date datePeremption = rs.getDate("date_peremption");
        if (datePeremption != null) {
            article.setDatePeremption(datePeremption.toLocalDate());
        }
        
        article.setCritique(rs.getBoolean("critique"));
        
        return article;
    }

    public String calculateTotalStockValue() {
        String sql = "SELECT SUM(quantite_stock * prix) AS total FROM article";
        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                return rs.getString("total");
            }
            return "0.0"+"dt";

        } catch (SQLException e) {
            e.printStackTrace();
            return "0.0";
        }
    }

// Méthodes supplémentaires utiles

    public int count() {
        String sql = "SELECT COUNT(*) AS total FROM article";
        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            return rs.next() ? rs.getInt("total") : 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }

    public List<String> getAllCategories() {
        List<String> categories = new ArrayList<>();
        String sql = "SELECT DISTINCT categorie FROM article ORDER BY categorie";

        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                categories.add(rs.getString("categorie"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return categories;
    }

    public boolean referenceExists(String reference) {
        String sql = "SELECT 1 FROM article WHERE reference = ? LIMIT 1";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setString(1, reference);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public void updateStock(String reference, int quantityChange) {
        String sql = "UPDATE article SET quantite_stock = quantite_stock + ? WHERE reference = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, quantityChange);
            stmt.setString(2, reference);
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}