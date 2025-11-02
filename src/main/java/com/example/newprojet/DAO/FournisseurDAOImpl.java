package com.example.newprojet.DAO;

import com.example.newprojet.User.Fournisseur;
import com.example.newprojet.Connect.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class FournisseurDAOImpl  {
    
    private Connection connection;
    
    public FournisseurDAOImpl() {
        this.connection = DatabaseConnection.getConnection();
    }
    

    public Fournisseur create(Fournisseur fournisseur) {
        String sql = "INSERT INTO fournisseur (code, nom, adresse, telephone, email) " +
                "VALUES (?, ?, ?, ?, ?)";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, fournisseur.getCode());
            stmt.setString(2, fournisseur.getNom());
            stmt.setString(3, fournisseur.getAdresse());
            stmt.setString(4, fournisseur.getTelephone());
            stmt.setString(5, fournisseur.getEmail());
            
            stmt.executeUpdate();
            return fournisseur;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }
    

    public Fournisseur update(Fournisseur fournisseur) {
        String sql = "UPDATE fournisseur SET nom = ?, adresse = " +
                "telephone = ?, email = ? WHERE code = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, fournisseur.getNom());
            stmt.setString(2, fournisseur.getAdresse());
            stmt.setString(3, fournisseur.getTelephone());
            stmt.setString(4, fournisseur.getEmail());
            stmt.setString(5, fournisseur.getCode());
            
            stmt.executeUpdate();
            return fournisseur;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }
    

    public void delete(Fournisseur fournisseur) {
        String sql = "DELETE FROM fournisseur WHERE code = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, fournisseur.getCode());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    

    public Fournisseur findById(String code) {
        String sql = "SELECT * FROM fournisseur WHERE code = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, code);
            
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToFournisseur(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return null;
    }
    

    public List<Fournisseur> findAll() {
        List<Fournisseur> fournisseurs = new ArrayList<>();
        String sql = "SELECT * FROM fournisseur";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                fournisseurs.add(mapResultSetToFournisseur(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return fournisseurs;
    }
    

    public List<Fournisseur> findByNom(String nom) {
        List<Fournisseur> fournisseurs = new ArrayList<>();
        String sql = "SELECT * FROM fournisseur WHERE nom LIKE ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, "%" + nom + "%");
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    fournisseurs.add(mapResultSetToFournisseur(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        return fournisseurs;
    }

    
    private Fournisseur mapResultSetToFournisseur(ResultSet rs) throws SQLException {
        Fournisseur fournisseur = new Fournisseur();
        fournisseur.setCode(rs.getString("code"));
        fournisseur.setNom(rs.getString("nom"));
        fournisseur.setAdresse(rs.getString("adresse"));
        fournisseur.setTelephone(rs.getString("telephone"));
        fournisseur.setEmail(rs.getString("email"));
        return fournisseur;
    }
}