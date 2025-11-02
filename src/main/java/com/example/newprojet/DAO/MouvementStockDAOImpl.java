package com.example.newprojet.DAO;


import com.example.newprojet.User.Article;
import com.example.newprojet.User.MouvementStock;


import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MouvementStockDAOImpl  {
    
    private Connection connection;
    private ArticleDAOImpl articleDAO;
    
    public MouvementStockDAOImpl() {
        this.connection = com.example.newprojet.Connect.DatabaseConnection.getConnection();
        this.articleDAO = new ArticleDAOImpl();
    }
    

    public MouvementStock create(MouvementStock mouvement) {
        String sql = "INSERT INTO mouvement_stock (reference_article, type, quantite, motif, date, utilisateur) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, mouvement.getArticle().getReference());
            stmt.setString(2, mouvement.getType());
            stmt.setInt(3, mouvement.getQuantite());
            stmt.setString(4, mouvement.getMotif());
            stmt.setTimestamp(5, Timestamp.valueOf(mouvement.getDate()));
            stmt.setString(6, mouvement.getUtilisateur());
            
            stmt.executeUpdate();
            
            // Récupérer l'ID généré
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    // Pas besoin de faire quoi que ce soit avec l'ID ici
                }
            }
            
            return mouvement;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }
    

    public MouvementStock update(MouvementStock mouvement) {
        // Les mouvements de stock ne sont généralement pas modifiés
        // mais on implémente quand même la méthode pour respecter l'interface
        return mouvement;
    }
    

    public void delete(MouvementStock mouvement) {
        // Les mouvements de stock ne sont généralement pas supprimés
        // mais on implémente quand même la méthode pour respecter l'interface
    }
    

    public MouvementStock findById(String id) {
        // Les mouvements de stock sont identifiés par un ID auto-incrémenté
        // Cette méthode n'est pas vraiment utilisée mais on l'implémente pour respecter l'interface
        String sql = "SELECT * FROM mouvement_stock WHERE id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, Integer.parseInt(id));
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToMouvementStock(rs);
                }
            }
        } catch (SQLException | NumberFormatException e) {
            e.printStackTrace();
        }
        
        return null;
    }
    

    public List<MouvementStock> findAll() {
        List<MouvementStock> mouvements = new ArrayList<>();
        String sql = "SELECT * FROM mouvement_stock";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                mouvements.add(mapResultSetToMouvementStock(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return mouvements;
    }
    

    public List<MouvementStock> findByArticle(Article article) {
        List<MouvementStock> mouvements = new ArrayList<>();
        String sql = "SELECT * FROM mouvement_stock WHERE reference_article = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, article.getReference());
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    mouvements.add(mapResultSetToMouvementStock(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return mouvements;
    }
    

    public List<MouvementStock> findByType(String type) {
        List<MouvementStock> mouvements = new ArrayList<>();
        String sql = "SELECT * FROM mouvement_stock WHERE type = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, type);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    mouvements.add(mapResultSetToMouvementStock(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return mouvements;
    }
    

    public List<MouvementStock> findByPeriode(LocalDate debut, LocalDate fin) {
        List<MouvementStock> mouvements = new ArrayList<>();
        String sql = "SELECT * FROM mouvement_stock WHERE date BETWEEN ? AND ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setTimestamp(1, Timestamp.valueOf(debut.atStartOfDay()));
            stmt.setTimestamp(2, Timestamp.valueOf(fin.plusDays(1).atStartOfDay()));
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    mouvements.add(mapResultSetToMouvementStock(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return mouvements;
    }
    

    public List<MouvementStock> findByUtilisateur(String utilisateur) {
        List<MouvementStock> mouvements = new ArrayList<>();
        String sql = "SELECT * FROM mouvement_stock WHERE utilisateur = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, utilisateur);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    mouvements.add(mapResultSetToMouvementStock(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return mouvements;
    }
    
    private MouvementStock mapResultSetToMouvementStock(ResultSet rs) throws SQLException {
        MouvementStock mouvement = new MouvementStock();
        
        String referenceArticle = rs.getString("reference_article");
        Article article = articleDAO.findById(referenceArticle);
        mouvement.setArticle(article);
        
        mouvement.setType(rs.getString("type"));
        mouvement.setQuantite(rs.getInt("quantite"));
        mouvement.setMotif(rs.getString("motif"));
        mouvement.setDate(rs.getTimestamp("date").toLocalDateTime());
        mouvement.setUtilisateur(rs.getString("utilisateur"));
        
        return mouvement;
    }
}