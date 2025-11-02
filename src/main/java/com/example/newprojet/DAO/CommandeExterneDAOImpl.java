package com.example.newprojet.DAO;

import com.example.newprojet.User.Article;
import com.example.newprojet.User.CommandeExterne;
import com.example.newprojet.User.Fournisseur;
import com.example.newprojet.User.LigneCommandeExterne;
import com.example.newprojet.Connect.DatabaseConnection;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CommandeExterneDAOImpl {
    
    private Connection connection;
    private FournisseurDAOImpl fournisseurDAO;
    private ArticleDAOImpl articleDAO;
    
    public CommandeExterneDAOImpl() {
        this.connection = DatabaseConnection.getConnection();
        this.fournisseurDAO = new FournisseurDAOImpl();
        this.articleDAO = new ArticleDAOImpl();
    }
    

    public CommandeExterne create(CommandeExterne commande) {
        String sql = "INSERT INTO commande_externe (numero, date_commande, code_fournisseur, etat, " +
                "utilisateur_creation, date_creation) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, commande.getNumero());
            stmt.setDate(2, Date.valueOf(commande.getDateCommande()));
            stmt.setString(3, commande.getFournisseur().getCode());
            stmt.setString(4, commande.getEtat());
            stmt.setString(5, commande.getUtilisateurCreation());
            stmt.setDate(6, Date.valueOf(commande.getDateCreation()));
            
            stmt.executeUpdate();
            
            // Ajouter les lignes de commande
            if (commande.getLignes() != null && !commande.getLignes().isEmpty()) {
                saveLignesCommande(commande);
            }
            
            return commande;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }
    

    public CommandeExterne update(CommandeExterne commande) {
        String sql = "UPDATE commande_externe SET date_commande = ?, date_livraison = ?, " +
                "code_fournisseur = ?, etat = ?, utilisateur_modification = ?, date_modification = ? " +
                "WHERE numero = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setDate(1, Date.valueOf(commande.getDateCommande()));
            
            if (commande.getDateLivraison() != null) {
                stmt.setDate(2, Date.valueOf(commande.getDateLivraison()));
            } else {
                stmt.setNull(2, Types.DATE);
            }
            
            stmt.setString(3, commande.getFournisseur().getCode());
            stmt.setString(4, commande.getEtat());
            stmt.setString(5, commande.getUtilisateurModification());
            
            if (commande.getDateModification() != null) {
                stmt.setDate(6, Date.valueOf(commande.getDateModification()));
            } else {
                stmt.setNull(6, Types.DATE);
            }
            
            stmt.setString(7, commande.getNumero());
            
            stmt.executeUpdate();
            
            // Mettre à jour les lignes de commande
            // D'abord supprimer les anciennes lignes
            String deleteSql = "DELETE FROM ligne_commande_externe WHERE numero_commande = ?";
            try (PreparedStatement deleteStmt = connection.prepareStatement(deleteSql)) {
                deleteStmt.setString(1, commande.getNumero());
                deleteStmt.executeUpdate();
            }
            
            // Puis ajouter les nouvelles
            if (commande.getLignes() != null && !commande.getLignes().isEmpty()) {
                saveLignesCommande(commande);
            }
            
            return commande;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }
    

    public void delete(CommandeExterne commande) {
        // D'abord supprimer les lignes de commande
        String deleteLignesSql = "DELETE FROM ligne_commande_externe WHERE numero_commande = ?";
        try (PreparedStatement stmt = connection.prepareStatement(deleteLignesSql)) {
            stmt.setString(1, commande.getNumero());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        // Puis supprimer la commande
        String sql = "DELETE FROM commande_externe WHERE numero = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, commande.getNumero());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    

    public CommandeExterne findById(String numero) {
        String sql = "SELECT * FROM commande_externe WHERE numero = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, numero);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    CommandeExterne commande = mapResultSetToCommandeExterne(rs);
                    loadLignesCommande(commande);
                    return commande;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return null;
    }
    

    public List<CommandeExterne> findAll() {
        List<CommandeExterne> commandes = new ArrayList<>();
        String sql = "SELECT * FROM commande_externe";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                CommandeExterne commande = mapResultSetToCommandeExterne(rs);
                loadLignesCommande(commande);
                commandes.add(commande);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return commandes;
    }
    

    public List<CommandeExterne> findByFournisseur(Fournisseur fournisseur) {
        List<CommandeExterne> commandes = new ArrayList<>();
        String sql = "SELECT * FROM commande_externe WHERE code_fournisseur = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, fournisseur.getCode());
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    CommandeExterne commande = mapResultSetToCommandeExterne(rs);
                    loadLignesCommande(commande);
                    commandes.add(commande);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return commandes;
    }
    

    public List<CommandeExterne> findByEtat(String etat) {
        List<CommandeExterne> commandes = new ArrayList<>();
        String sql = "SELECT * FROM commande_externe WHERE etat = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, etat);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    CommandeExterne commande = mapResultSetToCommandeExterne(rs);
                    loadLignesCommande(commande);
                    commandes.add(commande);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return commandes;
    }
    

    public List<CommandeExterne> findByPeriode(LocalDate debut, LocalDate fin) {
        List<CommandeExterne> commandes = new ArrayList<>();
        String sql = "SELECT * FROM commande_externe WHERE date_commande BETWEEN ? AND ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setDate(1, Date.valueOf(debut));
            stmt.setDate(2, Date.valueOf(fin));
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    CommandeExterne commande = mapResultSetToCommandeExterne(rs);
                    loadLignesCommande(commande);
                    commandes.add(commande);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return commandes;
    }
    
    private CommandeExterne mapResultSetToCommandeExterne(ResultSet rs) throws SQLException {
        CommandeExterne commande = new CommandeExterne();
        commande.setNumero(rs.getString("numero"));
        commande.setDateCommande(rs.getDate("date_commande").toLocalDate());
        
        Date dateLivraison = rs.getDate("date_livraison");
        if (dateLivraison != null) {
            commande.setDateLivraison(dateLivraison.toLocalDate());
        }
        
        String codeFournisseur = rs.getString("code_fournisseur");
        if (codeFournisseur != null) {
            Fournisseur fournisseur = fournisseurDAO.findById(codeFournisseur);
            commande.setFournisseur(fournisseur);
        }
        
        commande.setEtat(rs.getString("etat"));
        commande.setUtilisateurCreation(rs.getString("utilisateur_creation"));
        commande.setDateCreation(rs.getDate("date_creation").toLocalDate());
        
        String utilisateurModification = rs.getString("utilisateur_modification");
        if (utilisateurModification != null) {
            commande.setUtilisateurModification(utilisateurModification);
        }
        
        Date dateModification = rs.getDate("date_modification");
        if (dateModification != null) {
            commande.setDateModification(dateModification.toLocalDate());
        }
        
        return commande;
    }

    private void loadLignesCommande(CommandeExterne commande) {
        ObservableList<LigneCommandeExterne> lignes = FXCollections.observableArrayList();
        String sql = "SELECT * FROM ligne_commande_externe WHERE numero_commande = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, commande.getNumero());

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    LigneCommandeExterne ligne = new LigneCommandeExterne();

                    String referenceArticle = rs.getString("reference_article");
                    Article article = articleDAO.findById(referenceArticle);
                    ligne.setArticle(article);

                    ligne.setQuantite(rs.getInt("quantite"));
                    ligne.setPrixUnitaire(rs.getDouble("prix_unitaire"));

                    lignes.add(ligne);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        commande.setLignes(lignes); // Plus besoin de cast
    }
    
    private void saveLignesCommande(CommandeExterne commande) {
        String sql = "INSERT INTO ligne_commande_externe (numero_commande, reference_article, quantite, prix_unitaire) " +
                "VALUES (?, ?, ?, ?)";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            for (LigneCommandeExterne ligne : commande.getLignes()) {
                stmt.setString(1, commande.getNumero());
                stmt.setString(2, ligne.getArticle().getReference());
                stmt.setInt(3, ligne.getQuantite());
                stmt.setDouble(4, ligne.getPrixUnitaire());
                stmt.addBatch();
            }
            stmt.executeBatch();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}