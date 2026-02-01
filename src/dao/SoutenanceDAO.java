package dao;

import models.Soutenance;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la gestion des opérations CRUD sur les soutenances
 */
public class SoutenanceDAO {

    private Connection connection;

    public SoutenanceDAO() {
        this.connection = DBConnection.getInstance().getConnection();
    }

    /**
     * Ajouter une nouvelle soutenance
     */
    public boolean ajouter(Soutenance soutenance) {
        String sql = "INSERT INTO SOUTENANCE (date, salle, note, idPFE) VALUES (?, ?, ?, ?)";

        try (PreparedStatement pst = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pst.setDate(1, soutenance.getDate());
            pst.setString(2, soutenance.getSalle());
            pst.setDouble(3, soutenance.getNote());
            pst.setInt(4, soutenance.getIdPFE());

            int rows = pst.executeUpdate();

            if (rows > 0) {
                try (ResultSet rs = pst.getGeneratedKeys()) {
                    if (rs.next()) {
                        soutenance.setIdSoutenance(rs.getInt(1));
                    }
                }

                // Mettre à jour l'état du PFE à "Soutenu"
                String updatePFE = "UPDATE PFE SET etat='Soutenu' WHERE idPFE=?";
                try (PreparedStatement pstUpdate = connection.prepareStatement(updatePFE)) {
                    pstUpdate.setInt(1, soutenance.getIdPFE());
                    pstUpdate.executeUpdate();
                }

                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Modifier une soutenance existante
     */
    public boolean modifier(Soutenance soutenance) {
        String sql = "UPDATE SOUTENANCE SET date=?, salle=?, note=? WHERE idSoutenance=?";

        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            pst.setDate(1, soutenance.getDate());
            pst.setString(2, soutenance.getSalle());
            pst.setDouble(3, soutenance.getNote());
            pst.setInt(4, soutenance.getIdSoutenance());

            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Supprimer une soutenance
     */
    public boolean supprimer(int idSoutenance) {
        // Récupérer l'idPFE avant suppression
        String getPFE = "SELECT idPFE FROM SOUTENANCE WHERE idSoutenance=?";
        int idPFE = -1;

        try (PreparedStatement pst = connection.prepareStatement(getPFE)) {
            pst.setInt(1, idSoutenance);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                idPFE = rs.getInt("idPFE");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        // Supprimer la soutenance
        String sql = "DELETE FROM SOUTENANCE WHERE idSoutenance=?";

        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            pst.setInt(1, idSoutenance);
            boolean deleted = pst.executeUpdate() > 0;

            if (deleted && idPFE != -1) {
                // Remettre l'état du PFE à "Validé"
                String updatePFE = "UPDATE PFE SET etat='Validé' WHERE idPFE=?";
                try (PreparedStatement pstUpdate = connection.prepareStatement(updatePFE)) {
                    pstUpdate.setInt(1, idPFE);
                    pstUpdate.executeUpdate();
                }
            }

            return deleted;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Récupérer une soutenance par son ID
     */
    public Soutenance getById(int idSoutenance) {
        String sql = "SELECT s.*, p.titre as titrePFE, " +
                "CONCAT(e.nom, ' ', e.prenom) as nomEtudiant " +
                "FROM SOUTENANCE s " +
                "JOIN PFE p ON s.idPFE = p.idPFE " +
                "JOIN ETUDIANT e ON p.idEtudiant = e.idEtudiant " +
                "WHERE s.idSoutenance=?";

        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            pst.setInt(1, idSoutenance);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                Soutenance soutenance = new Soutenance(
                        rs.getInt("idSoutenance"),
                        rs.getDate("date"),
                        rs.getString("salle"),
                        rs.getDouble("note"),
                        rs.getInt("idPFE")
                );
                soutenance.setTitrePFE(rs.getString("titrePFE"));
                soutenance.setNomEtudiant(rs.getString("nomEtudiant"));
                return soutenance;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Récupérer toutes les soutenances
     */
    public List<Soutenance> getAll() {
        List<Soutenance> soutenances = new ArrayList<>();
        String sql = "SELECT s.*, p.titre as titrePFE, " +
                "CONCAT(e.nom, ' ', e.prenom) as nomEtudiant " +
                "FROM SOUTENANCE s " +
                "JOIN PFE p ON s.idPFE = p.idPFE " +
                "JOIN ETUDIANT e ON p.idEtudiant = e.idEtudiant " +
                "ORDER BY s.date DESC";

        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Soutenance soutenance = new Soutenance(
                        rs.getInt("idSoutenance"),
                        rs.getDate("date"),
                        rs.getString("salle"),
                        rs.getDouble("note"),
                        rs.getInt("idPFE")
                );
                soutenance.setTitrePFE(rs.getString("titrePFE"));
                soutenance.setNomEtudiant(rs.getString("nomEtudiant"));
                soutenances.add(soutenance);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return soutenances;
    }

    /**
     * Obtenir les soutenances par date
     */
    public List<Soutenance> getSoutenancesParDate(Date date) {
        List<Soutenance> soutenances = new ArrayList<>();
        String sql = "SELECT s.*, p.titre as titrePFE, " +
                "CONCAT(e.nom, ' ', e.prenom) as nomEtudiant " +
                "FROM SOUTENANCE s " +
                "JOIN PFE p ON s.idPFE = p.idPFE " +
                "JOIN ETUDIANT e ON p.idEtudiant = e.idEtudiant " +
                "WHERE s.date = ? " +
                "ORDER BY s.salle";

        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            pst.setDate(1, date);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                Soutenance soutenance = new Soutenance(
                        rs.getInt("idSoutenance"),
                        rs.getDate("date"),
                        rs.getString("salle"),
                        rs.getDouble("note"),
                        rs.getInt("idPFE")
                );
                soutenance.setTitrePFE(rs.getString("titrePFE"));
                soutenance.setNomEtudiant(rs.getString("nomEtudiant"));
                soutenances.add(soutenance);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return soutenances;
    }

    /**
     * Calculer la moyenne des notes
     */
    public double getMoyenneNotes() {
        String sql = "SELECT AVG(note) as moyenne FROM SOUTENANCE";

        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            if (rs.next()) {
                return rs.getDouble("moyenne");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0.0;
    }

    /**
     * Vérifier si un PFE a déjà une soutenance
     */
    public boolean pfeAUneSoutenance(int idPFE) {
        String sql = "SELECT COUNT(*) FROM SOUTENANCE WHERE idPFE=?";

        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            pst.setInt(1, idPFE);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}