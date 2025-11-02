package com.example.newprojet.DAO;


import com.example.newprojet.User.Article;
import com.example.newprojet.User.CommandeInterne;
import com.example.newprojet.User.LigneCommandeInterne;
import com.example.newprojet.User.LocalStockage;
import com.example.newprojet.User.Service;
import com.example.newprojet.Connect.DatabaseConnection;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CommandeInterneDAOImpl  {
    
    private Connection connection;
    private ServiceDAOImpl serviceDAO;
    private ArticleDAOImpl articleDAO;
    private LocalStockageDAOImpl localDAO;
    
    public CommandeInterneDAOImpl() {
        this.connection = DatabaseConnection.getConnection();
        this.serviceDAO = new ServiceDAOImpl();
        this.articleDAO = new ArticleDAOImpl();
        this.localDAO = new LocalStockageDAOImpl();
    }
    

    public CommandeInterne create(CommandeInterne commande) {
        String sql = "INSERT INTO commande_interne (numero, date_commande, code_service, etat, " +
                "utilisateur_creation, date_creation, code_local) VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, commande.getNumero());
            stmt.setDate(2, Date.valueOf(commande.getDateCommande()));
            stmt.setString(3, commande.getService().getCode());
            stmt.setString(4, commande.getEtat());
            stmt.setString(5, commande.getUtilisateurCreation());
            stmt.setDate(6, Date.valueOf(commande.getDateCreation()));
            stmt.setString(7, commande.getCodeLocal());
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
    

    public CommandeInterne update(CommandeInterne commande) {
        String sql = "UPDATE commande_interne SET date_commande = ?, code_service = ?, etat = ?, " +
                "utilisateur_modification = ?, date_modification = ?, code_local = ? WHERE numero = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setDate(1, Date.valueOf(commande.getDateCommande()));
            stmt.setString(2, commande.getService().getCode());
            stmt.setString(3, commande.getEtat());
            stmt.setString(4, commande.getUtilisateurModification());

            
            if (commande.getDateModification() != null) {
                stmt.setDate(5, Date.valueOf(commande.getDateModification()));
            } else {
                stmt.setNull(5, Types.DATE);
            }
            stmt.setString(6, commande.getCodeLocal());
            stmt.setString(7, commande.getNumero());
            
            stmt.executeUpdate();
            
            // Mettre à jour les lignes de commande
            // D'abord supprimer les anciennes lignes
            String deleteSql = "DELETE FROM ligne_commande_interne WHERE numero_commande = ?";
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
    

    public void delete(CommandeInterne commande) {
        // D'abord supprimer les lignes de commande
        String deleteLignesSql = "DELETE FROM ligne_commande_interne WHERE numero_commande = ?";
        try (PreparedStatement stmt = connection.prepareStatement(deleteLignesSql)) {
            stmt.setString(1, commande.getNumero());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        // Puis supprimer la commande
        String sql = "DELETE FROM commande_interne WHERE numero = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, commande.getNumero());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    

    public CommandeInterne findById(String numero) {
        String sql = "SELECT * FROM commande_interne WHERE numero = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, numero);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    CommandeInterne commande = mapResultSetToCommandeInterne(rs);
                    loadLignesCommande(commande);
                    return commande;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return null;
    }
    

    public List<CommandeInterne> findAll() {
        List<CommandeInterne> commandes = new ArrayList<>();
        String sql = "SELECT * FROM commande_interne";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                CommandeInterne commande = mapResultSetToCommandeInterne(rs);
                loadLignesCommande(commande);
                commandes.add(commande);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return commandes;
    }
    

    public List<CommandeInterne> findByService(Service service) {
        List<CommandeInterne> commandes = new ArrayList<>();
        String sql = "SELECT * FROM commande_interne WHERE code_service = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, service.getCode());
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    CommandeInterne commande = mapResultSetToCommandeInterne(rs);
                    loadLignesCommande(commande);
                    commandes.add(commande);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return commandes;
    }
    

    public List<CommandeInterne> findByEtat(String etat) {
        List<CommandeInterne> commandes = new ArrayList<>();
        String sql = "SELECT * FROM commande_interne WHERE etat = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, etat);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    CommandeInterne commande = mapResultSetToCommandeInterne(rs);
                    loadLignesCommande(commande);
                    commandes.add(commande);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return commandes;
    }
    

    public List<CommandeInterne> findByPeriode(LocalDate debut, LocalDate fin) {
        List<CommandeInterne> commandes = new ArrayList<>();
        String sql = "SELECT * FROM commande_interne WHERE date_commande BETWEEN ? AND ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setDate(1, Date.valueOf(debut));
            stmt.setDate(2, Date.valueOf(fin));
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    CommandeInterne commande = mapResultSetToCommandeInterne(rs);
                    loadLignesCommande(commande);
                    commandes.add(commande);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return commandes;
    }
    
    private CommandeInterne mapResultSetToCommandeInterne(ResultSet rs) throws SQLException {
        CommandeInterne commande = new CommandeInterne();
        commande.setNumero(rs.getString("numero"));
        commande.setDateCommande(rs.getDate("date_commande").toLocalDate());
        
        String codeService = rs.getString("code_service");
        if (codeService != null) {
            Service service = serviceDAO.findById(codeService);
            commande.setService(service);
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
        commande.setCodeLocal(rs.getString("code_local"));
        return commande;
    }

    private void loadLignesCommande(CommandeInterne commande) {
        ObservableList<LigneCommandeInterne> lignes = FXCollections.observableArrayList();
        String sql = "SELECT * FROM ligne_commande_interne WHERE numero_commande = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, commande.getNumero());

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    LigneCommandeInterne ligne = new LigneCommandeInterne();

                    String referenceArticle = rs.getString("reference_article");
                    Article article = articleDAO.findById(referenceArticle);
                    ligne.setArticle(article);

                    ligne.setQuantite(rs.getInt("quantite"));

                    String codeLocal = rs.getString("code_local");
                    if (codeLocal != null && !codeLocal.isEmpty()) {
                        LocalStockage local = localDAO.findById(codeLocal);
                        ligne.setLocal(local);
                    }

                    lignes.add(ligne);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        commande.setLignes(lignes); // Plus besoin de cast
    }
    
    private void saveLignesCommande(CommandeInterne commande) {
        String sql = "INSERT INTO ligne_commande_interne (numero_commande, reference_article, quantite, code_local) " +
                "VALUES (?, ?, ?, ?)";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            for (LigneCommandeInterne ligne : commande.getLignes()) {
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
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}