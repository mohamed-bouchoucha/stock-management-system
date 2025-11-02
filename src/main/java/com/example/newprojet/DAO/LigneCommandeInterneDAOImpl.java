package com.example.newprojet.DAO;


import com.example.newprojet.User.Article;
import com.example.newprojet.User.CommandeInterne;
import com.example.newprojet.User.LigneCommandeInterne;
import com.example.newprojet.User.LocalStockage;
import com.example.newprojet.Connect.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LigneCommandeInterneDAOImpl  {
    
    private Connection connection;
    private ArticleDAOImpl articleDAO;
    private LocalStockageDAOImpl localDAO;
    
    public LigneCommandeInterneDAOImpl() {
        this.connection = DatabaseConnection.getConnection();
        this.articleDAO = new ArticleDAOImpl();
        this.localDAO = new LocalStockageDAOImpl();
    }
    

    public LigneCommandeInterne create(LigneCommandeInterne ligne) {
        // Cette méthode n'est pas utilisée directement car les lignes de commande
        // sont créées en même temps que la commande ou via saveLignesCommande
        return null;
    }
    

    public LigneCommandeInterne update(LigneCommandeInterne ligne) {
        // Cette méthode n'est pas utilisée directement car les lignes de commande
        // sont mises à jour en même temps que la commande ou via saveLignesCommande
        return null;
    }
    

    public void delete(LigneCommandeInterne ligne) {
        // Cette méthode n'est pas utilisée directement car les lignes de commande
        // sont supprimées en même temps que la commande ou via deleteLignesCommande
    }
    

    public LigneCommandeInterne findById(String id) {
        // Les lignes de commande n'ont pas d'ID unique, elles sont identifiées par
        // la combinaison de la commande et de l'article
        return null;
    }
    

    public List<LigneCommandeInterne> findAll() {
        List<LigneCommandeInterne> lignes = new ArrayList<>();
        String sql = "SELECT * FROM ligne_commande_interne";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                lignes.add(mapResultSetToLigneCommandeInterne(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return lignes;
    }
    

    public List<LigneCommandeInterne> findByCommande(CommandeInterne commande) {
        List<LigneCommandeInterne> lignes = new ArrayList<>();
        String sql = "SELECT * FROM ligne_commande_interne WHERE numero_commande = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, commande.getNumero());
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    LigneCommandeInterne ligne = mapResultSetToLigneCommandeInterne(rs);
                    lignes.add(ligne);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return lignes;
    }
    

    public List<LigneCommandeInterne> findByArticle(Article article) {
        List<LigneCommandeInterne> lignes = new ArrayList<>();
        String sql = "SELECT * FROM ligne_commande_interne WHERE reference_article = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, article.getReference());
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    LigneCommandeInterne ligne = mapResultSetToLigneCommandeInterne(rs);
                    lignes.add(ligne);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return lignes;
    }
    

    public List<LigneCommandeInterne> findByLocal(LocalStockage local) {
        List<LigneCommandeInterne> lignes = new ArrayList<>();
        String sql = "SELECT * FROM ligne_commande_interne WHERE code_local = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, local.getCode());
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    LigneCommandeInterne ligne = mapResultSetToLigneCommandeInterne(rs);
                    lignes.add(ligne);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return lignes;
    }
    

    public boolean saveLignesCommande(CommandeInterne commande, List<LigneCommandeInterne> lignes) {
        // D'abord supprimer les anciennes lignes
        if (!deleteLignesCommande(commande)) {
            return false;
        }
        
        // Puis ajouter les nouvelles
        String sql = "INSERT INTO ligne_commande_interne (numero_commande, reference_article, quantite, code_local) " +
                "VALUES (?, ?, ?, ?)";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            for (LigneCommandeInterne ligne : lignes) {
                stmt.setString(1, commande.getNumero());
                stmt.setString(2, ligne.getArticle().getReference());
                stmt.setInt(3, ligne.getQuantite());
                
                if (ligne.getLocal() != null) {
                    stmt.setString(4, ligne.getLocal().getCode());
                } else {
                    stmt.setNull(4, Types.VARCHAR);
                }
                
                stmt.addBatch();
            }
            stmt.executeBatch();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    

    public boolean deleteLignesCommande(CommandeInterne commande) {
        String sql = "DELETE FROM ligne_commande_interne WHERE numero_commande = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, commande.getNumero());
            stmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    
    private LigneCommandeInterne mapResultSetToLigneCommandeInterne(ResultSet rs) throws SQLException {
        LigneCommandeInterne ligne = new LigneCommandeInterne();
        
        String referenceArticle = rs.getString("reference_article");
        Article article = articleDAO.findById(referenceArticle);
        ligne.setArticle(article);
        
        ligne.setQuantite(rs.getInt("quantite"));
        
        String codeLocal = rs.getString("code_local");
        if (codeLocal != null) {
            LocalStockage local = localDAO.findById(codeLocal);
            ligne.setLocal(local);
        }
        
        return ligne;
    }
}