package com.example.newprojet.DAO;

import com.example.newprojet.User.Service;
import com.example.newprojet.Connect.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServiceDAOImpl {

    private Connection connection;

    public ServiceDAOImpl() {
        this.connection = DatabaseConnection.getConnection();
    }

    public Service create(Service service) {
        String sql = "INSERT INTO service (code, nom, responsable) VALUES (?, ?, ?)";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, service.getCode());
            stmt.setString(2, service.getNom());
            stmt.setString(3, service.getResponsable());

            stmt.executeUpdate();
            return service;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public Service update(Service service) {
        String sql = "UPDATE service SET nom = ?, responsable = ? WHERE code = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, service.getNom());
            stmt.setString(2, service.getResponsable());
            stmt.setString(3, service.getCode());

            stmt.executeUpdate();
            return service;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public void delete(Service service) {
        String sql = "DELETE FROM service WHERE code = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, service.getCode());
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public Service findById(String code) {
        String sql = "SELECT code, nom, responsable FROM service WHERE code = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, code);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToService(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public List<Service> findAll() {
        List<Service> services = new ArrayList<>();
        String sql = "SELECT code, nom, responsable FROM service";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                services.add(mapResultSetToService(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return services;
    }

    public List<Service> findByNom(String nom) {
        List<Service> services = new ArrayList<>();
        String sql = "SELECT code, nom, responsable FROM service WHERE nom LIKE ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, "%" + nom + "%");

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    services.add(mapResultSetToService(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return services;
    }

    public List<Service> findByResponsable(String responsable) {
        List<Service> services = new ArrayList<>();
        String sql = "SELECT code, nom, responsable FROM service WHERE responsable LIKE ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, "%" + responsable + "%");

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    services.add(mapResultSetToService(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return services;
    }

    private Service mapResultSetToService(ResultSet rs) throws SQLException {
        if (rs == null) {
            throw new SQLException("ResultSet is null");
        }

        Service service = new Service();

        try {
            // Get column values with null checks
            String code = rs.getString("code");
            String nom = rs.getString("nom");
            String responsable = rs.getString("responsable");

            // Set regular properties
            service.setCode(code != null ? code : "");
            service.setNom(nom != null ? nom : "");
            service.setResponsable(responsable != null ? responsable : "");

            // If your Service class uses JavaFX properties, uncomment these lines
            /*
            // Set JavaFX properties if they exist (using reflection to check)
            try {
                if (Service.class.getMethod("codeProperty") != null) {
                    service.codeProperty().set(code != null ? code : "");
                }
                if (Service.class.getMethod("nomProperty") != null) {
                    service.nomProperty().set(nom != null ? nom : "");
                }
                if (Service.class.getMethod("responsableProperty") != null) {
                    service.responsableProperty().set(responsable != null ? responsable : "");
                }
            } catch (NoSuchMethodException e) {
                // JavaFX properties not found, using regular properties is fine
            }
            */

        } catch (SQLException e) {
            System.err.println("Error mapping ResultSet to Service: " + e.getMessage());
            throw e; // Re-throw to be handled by the calling method
        }

        return service;
    }
}