package com.example.newprojet.DAO;


import com.example.newprojet.User.Article;
import com.example.newprojet.User.CommandeExterne;
import com.example.newprojet.User.LigneCommandeExterne;
import com.example.newprojet.Connect.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LigneCommandeExterneDAOImpl  {
    
    private Connection connection;
    private ArticleDAOImpl articleDAO;
    
    public LigneCommandeExterneDAOImpl() {
        this.connection = DatabaseConnection.getConnection();
        this.articleDAO = new ArticleDAOImpl();
    }
    

    public LigneCommandeExterne create(LigneCommandeExterne ligne) {
        // Cette méthode n'est pas utilisée directement car les lignes de commande
        // sont créées en même temps que la commande ou via saveLignesCommande
        return null;
    }
    

    public LigneCommandeExterne update(LigneCommandeExterne ligne) {
        // Cette méthode n'est pas utilisée directement car les lignes de commande
        // sont mises à jour en même temps que la commande ou via saveLignesCommande
        return null;
    }
    

    public void delete(LigneCommandeExterne ligne) {
        // Cette méthode n'est pas utilisée directement car les lignes de commande
        // sont supprimées en même temps que la commande ou via deleteLignesCommande
    }
    

    public LigneCommandeExterne findById(String id) {
        // Les lignes de commande n'ont pas d'ID unique, elles sont identifiées par
        // la combinaison de la commande et de l'article
        return null;
    }
    

    public List<LigneCommandeExterne> findAll() {
        List<LigneCommandeExterne> lignes = new ArrayList<>();
        String sql = "SELECT * FROM ligne_commande_externe";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                lignes.add(mapResultSetToLigneCommandeExterne(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return lignes;
    }
    

    public List<LigneCommandeExterne> findByCommande(CommandeExterne commande) {
        List<LigneCommandeExterne> lignes = new ArrayList<>();
        String sql = "SELECT * FROM ligne_commande_externe WHERE numero_commande = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, commande.getNumero());
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    LigneCommandeExterne ligne = mapResultSetToLigneCommandeExterne(rs);
                    lignes.add(ligne);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return lignes;
    }
    

    public List<LigneCommandeExterne> findByArticle(Article article) {
        List<LigneCommandeExterne> lignes = new ArrayList<>();
        String sql = "SELECT * FROM ligne_commande_externe WHERE reference_article = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, article.getReference());
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    LigneCommandeExterne ligne = mapResultSetToLigneCommandeExterne(rs);
                    lignes.add(ligne);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return lignes;
    }
    

    public boolean saveLignesCommande(CommandeExterne commande, List<LigneCommandeExterne> lignes) {
        // D'abord supprimer les anciennes lignes
        if (!deleteLignesCommande(commande)) {
            return false;
        }
        
        // Puis ajouter les nouvelles
        String sql = "INSERT INTO ligne_commande_externe (numero_commande, reference_article, quantite, prix_unitaire) " +
                "VALUES (?, ?, ?, ?)";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            for (LigneCommandeExterne ligne : lignes) {
                stmt.setString(1, commande.getNumero());
                stmt.setString(2, ligne.getArticle().getReference());
                stmt.setInt(3, ligne.getQuantite());
                stmt.setDouble(4, ligne.getPrixUnitaire());
                stmt.addBatch();
            }
            stmt.executeBatch();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    

    public boolean deleteLignesCommande(CommandeExterne commande) {
        String sql = "DELETE FROM ligne_commande_externe WHERE numero_commande = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, commande.getNumero());
            stmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    private LigneCommandeExterne mapResultSetToLigneCommandeExterne(ResultSet rs) throws SQLException {
        LigneCommandeExterne ligne = new LigneCommandeExterne();
        
        String referenceArticle = rs.getString("reference_article");
        Article article = articleDAO.findById(referenceArticle);
        ligne.setArticle(article);
        
        ligne.setQuantite(rs.getInt("quantite"));
        ligne.setPrixUnitaire(rs.getDouble("prix_unitaire"));
        
        return ligne;
    }
}