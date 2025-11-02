package com.example.newprojet.DAO;

import com.example.newprojet.Connect.DatabaseConnection;
import com.example.newprojet.User.Article;
import com.example.newprojet.User.Inventaire;
import com.example.newprojet.User.LocalStockage;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Implémentation com.example.newprojet.DAO pour la gestion des inventaires.
 */
public class InventaireDAOImpl  {
    private final Connection connection;
    private final ArticleDAOImpl articleDAO;
    private final LocalStockageDAOImpl localDAO;

    /**
     * Constructeur.
     */
    public InventaireDAOImpl() {
        this.connection = DatabaseConnection.getConnection();
        this.articleDAO = new ArticleDAOImpl();
        this.localDAO = new LocalStockageDAOImpl();
    }


    public Inventaire find(int id) {
        Inventaire inventaire = null;
        String sql = "SELECT * FROM inventaire WHERE id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                inventaire = createInventaireFromResultSet(rs);
                loadLignesInventaire(inventaire);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return inventaire;
    }


    public List<Inventaire> findAll() {
        List<Inventaire> inventaires = new ArrayList<>();
        String sql = "SELECT * FROM inventaire ORDER BY date_inventaire DESC";

        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Inventaire inventaire = createInventaireFromResultSet(rs);
                loadLignesInventaire(inventaire);
                inventaires.add(inventaire);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return inventaires;
    }


    public Inventaire create(Inventaire inventaire) {
        String sql = "INSERT INTO inventaire (reference, date_inventaire, description, etat, responsable, local_id) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, inventaire.getReference());
            pstmt.setObject(2, inventaire.getDateInventaire());
            pstmt.setString(3, inventaire.getDescription());
            pstmt.setString(4, inventaire.getEtat());
            pstmt.setString(5, inventaire.getResponsable());
            pstmt.setString(6, inventaire.getLocalStockage().getCode());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        inventaire.setId(generatedKeys.getInt(1));
                        saveLignesInventaire(inventaire);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return inventaire;
    }


    public Inventaire update(Inventaire inventaire) {
        String sql = "UPDATE inventaire SET reference = ?, date_inventaire = ?, description = ?, " +
                "etat = ?, responsable = ?, local_id = ? WHERE id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, inventaire.getReference());
            pstmt.setObject(2, inventaire.getDateInventaire());
            pstmt.setString(3, inventaire.getDescription());
            pstmt.setString(4, inventaire.getEtat());
            pstmt.setString(5, inventaire.getResponsable());
            pstmt.setString(6, inventaire.getLocalStockage().getCode());
            pstmt.setInt(7, inventaire.getId());

            pstmt.executeUpdate();

            // Mettre à jour les lignes d'inventaire
            deleteLignesInventaire(inventaire.getId());
            saveLignesInventaire(inventaire);
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return inventaire;
    }


    public void delete(Inventaire inventaire) throws SQLException {
        // Supprimer d'abord les lignes d'inventaire
        deleteLignesInventaire(inventaire.getId());

        // Puis supprimer l'inventaire
        String sql = "DELETE FROM inventaire WHERE id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, inventaire.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Trouve les inventaires par état.
     *
     * @param etat L'état recherché
     * @return Liste des inventaires correspondants
     */
    public List<Inventaire> findByEtat(String etat) {
        List<Inventaire> inventaires = new ArrayList<>();
        String sql = "SELECT * FROM inventaire WHERE etat = ? ORDER BY date_inventaire DESC";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, etat);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Inventaire inventaire = createInventaireFromResultSet(rs);
                loadLignesInventaire(inventaire);
                inventaires.add(inventaire);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return inventaires;
    }

    /**
     * Trouve les inventaires par local de stockage.
     *
     * @param localId L'ID du local de stockage
     * @return Liste des inventaires correspondants
     */
    public List<Inventaire> findByLocal(int localId) {
        List<Inventaire> inventaires = new ArrayList<>();
        String sql = "SELECT * FROM inventaire WHERE local_id = ? ORDER BY date_inventaire DESC";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, localId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Inventaire inventaire = createInventaireFromResultSet(rs);
                loadLignesInventaire(inventaire);
                inventaires.add(inventaire);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return inventaires;
    }

    /**
     * Trouve les inventaires par période.
     *
     * @param debut Date de début
     * @param fin   Date de fin
     * @return Liste des inventaires correspondants
     */
    public List<Inventaire> findByPeriode(LocalDate debut, LocalDate fin) {
        List<Inventaire> inventaires = new ArrayList<>();
        String sql = "SELECT * FROM inventaire WHERE date_inventaire BETWEEN ? AND ? ORDER BY date_inventaire DESC";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setObject(1, debut);
            pstmt.setObject(2, fin);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Inventaire inventaire = createInventaireFromResultSet(rs);
                loadLignesInventaire(inventaire);
                inventaires.add(inventaire);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return inventaires;
    }

    /**
     * Valide un inventaire et met à jour les stocks.
     *
     * @param inventaire L'inventaire à valider
     * @return true si la validation a réussi, false sinon
     */
    public boolean validerInventaire(Inventaire inventaire) {
        boolean success = false;

        // Commencer une transaction
        try {
            connection.setAutoCommit(false);

            // Mettre à jour l'état de l'inventaire
            String updateInventaireSql = "UPDATE inventaire SET etat = 'TERMINÉ' WHERE id = ?";
            try (PreparedStatement pstmt = connection.prepareStatement(updateInventaireSql)) {
                pstmt.setInt(1, inventaire.getId());
                pstmt.executeUpdate();
            }

            // Mettre à jour les stocks des articles
            for (Inventaire.LigneInventaire ligne : inventaire.getLignesInventaire()) {
                String updateArticleSql = "UPDATE article SET quantite_stock = ? WHERE id = ?";
                try (PreparedStatement pstmt = connection.prepareStatement(updateArticleSql)) {
                    pstmt.setInt(1, ligne.getQuantiteReelle());
                    pstmt.setString(2, ligne.getArticle().getReference());
                    pstmt.executeUpdate();
                }
            }

            // Valider la transaction
            connection.commit();
            success = true;
        } catch (SQLException e) {
            try {
                connection.rollback();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            e.printStackTrace();
        } finally {
            try {
                connection.setAutoCommit(true);
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        return success;
    }

    /**
     * Crée un objet Inventaire à partir d'un ResultSet.
     *
     * @param rs Le ResultSet contenant les données
     * @return L'objet Inventaire créé
     * @throws SQLException En cas d'erreur SQL
     */
    private Inventaire createInventaireFromResultSet(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String reference = rs.getString("reference");
        LocalDate dateInventaire = rs.getObject("date_inventaire", LocalDate.class);
        String description = rs.getString("description");
        String etat = rs.getString("etat");
        String responsable = rs.getString("responsable");
        String localId = rs.getString("local_id");

        LocalStockage local = localDAO.findById(localId);

        return new Inventaire(id, dateInventaire, reference, description, etat, responsable, local);
    }

    /**
     * Charge les lignes d'inventaire pour un inventaire donné.
     *
     * @param inventaire L'inventaire pour lequel charger les lignes
     * @throws SQLException En cas d'erreur SQL
     */
    private void loadLignesInventaire(Inventaire inventaire) throws SQLException {
        String sql = "SELECT * FROM ligne_inventaire WHERE inventaire_id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, inventaire.getId());
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                int id = rs.getInt("id");
                String articleId = rs.getString("article_id");
                int quantiteTheorique = rs.getInt("quantite_theorique");
                int quantiteReelle = rs.getInt("quantite_reelle");
                String observations = rs.getString("observations");

                Article article = articleDAO.findById(articleId);

                Inventaire.LigneInventaire ligne = new Inventaire.LigneInventaire(
                        id, article, quantiteTheorique, quantiteReelle, observations);

                inventaire.addLigneInventaire(ligne);
            }
        }
    }

    /**
     * Sauvegarde les lignes d'inventaire pour un inventaire donné.
     *
     * @param inventaire L'inventaire pour lequel sauvegarder les lignes
     * @throws SQLException En cas d'erreur SQL
     */
    private void saveLignesInventaire(Inventaire inventaire) throws SQLException {
        String sql = "INSERT INTO ligne_inventaire (inventaire_id, article_id, quantite_theorique, " +
                "quantite_reelle, observations) VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            for (Inventaire.LigneInventaire ligne : inventaire.getLignesInventaire()) {
                pstmt.setInt(1, inventaire.getId());
                pstmt.setString(2, ligne.getArticle().getReference());
                pstmt.setInt(3, ligne.getQuantiteTheorique());
                pstmt.setInt(4, ligne.getQuantiteReelle());
                pstmt.setString(5, ligne.getObservations());

                pstmt.executeUpdate();

                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        ligne.setId(generatedKeys.getInt(1));
                    }
                }
            }
        }
    }

    /**
     * Supprime toutes les lignes d'inventaire pour un inventaire donné.
     *
     * @param inventaireId L'ID de l'inventaire
     * @throws SQLException En cas d'erreur SQL
     */
    private void deleteLignesInventaire(int inventaireId) throws SQLException {
        String sql = "DELETE FROM ligne_inventaire WHERE inventaire_id = ?";

        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setInt(1, inventaireId);
            pstmt.executeUpdate();
        }
    }
}