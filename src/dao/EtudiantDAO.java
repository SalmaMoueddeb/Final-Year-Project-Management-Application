package dao;

import models.Etudiant;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la gestion des opérations CRUD sur les étudiants
 */
public class EtudiantDAO {

    private Connection connection;

    public EtudiantDAO() {
        this.connection = DBConnection.getInstance().getConnection();
    }

    /**
     * Ajouter un nouvel étudiant
     */
    public boolean ajouter(Etudiant etudiant) {
        String sql = "INSERT INTO ETUDIANT (nom, prenom, email, classe) VALUES (?, ?, ?, ?)";

        try (PreparedStatement pst = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pst.setString(1, etudiant.getNom());
            pst.setString(2, etudiant.getPrenom());
            pst.setString(3, etudiant.getEmail());
            pst.setString(4, etudiant.getClasse());

            int rows = pst.executeUpdate();

            if (rows > 0) {
                try (ResultSet rs = pst.getGeneratedKeys()) {
                    if (rs.next()) {
                        etudiant.setIdEtudiant(rs.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Modifier un étudiant existant
     */
    public boolean modifier(Etudiant etudiant) {
        String sql = "UPDATE ETUDIANT SET nom=?, prenom=?, email=?, classe=? WHERE idEtudiant=?";

        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            pst.setString(1, etudiant.getNom());
            pst.setString(2, etudiant.getPrenom());
            pst.setString(3, etudiant.getEmail());
            pst.setString(4, etudiant.getClasse());
            pst.setInt(5, etudiant.getIdEtudiant());

            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Supprimer un étudiant
     */
    public boolean supprimer(int idEtudiant) {
        String sql = "DELETE FROM ETUDIANT WHERE idEtudiant=?";

        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            pst.setInt(1, idEtudiant);
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Récupérer un étudiant par son ID
     */
    public Etudiant getById(int idEtudiant) {
        String sql = "SELECT * FROM ETUDIANT WHERE idEtudiant=?";

        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            pst.setInt(1, idEtudiant);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                return new Etudiant(
                        rs.getInt("idEtudiant"),
                        rs.getString("nom"),
                        rs.getString("prenom"),
                        rs.getString("email"),
                        rs.getString("classe")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Récupérer tous les étudiants
     */
    public List<Etudiant> getAll() {
        List<Etudiant> etudiants = new ArrayList<>();
        String sql = "SELECT * FROM ETUDIANT ORDER BY nom, prenom";

        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Etudiant etudiant = new Etudiant(
                        rs.getInt("idEtudiant"),
                        rs.getString("nom"),
                        rs.getString("prenom"),
                        rs.getString("email"),
                        rs.getString("classe")
                );
                etudiants.add(etudiant);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return etudiants;
    }

    /**
     * Rechercher des étudiants par nom
     */
    public List<Etudiant> rechercherParNom(String nom) {
        List<Etudiant> etudiants = new ArrayList<>();
        String sql = "SELECT * FROM ETUDIANT WHERE nom LIKE ? OR prenom LIKE ? ORDER BY nom";

        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            String pattern = "%" + nom + "%";
            pst.setString(1, pattern);
            pst.setString(2, pattern);

            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                Etudiant etudiant = new Etudiant(
                        rs.getInt("idEtudiant"),
                        rs.getString("nom"),
                        rs.getString("prenom"),
                        rs.getString("email"),
                        rs.getString("classe")
                );
                etudiants.add(etudiant);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return etudiants;
    }

    /**
     * Vérifier si un email existe déjà
     */
    public boolean emailExiste(String email, int idEtudiant) {
        String sql = "SELECT COUNT(*) FROM ETUDIANT WHERE email=? AND idEtudiant != ?";

        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            pst.setString(1, email);
            pst.setInt(2, idEtudiant);

            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Obtenir les étudiants sans PFE
     */
    public List<Etudiant> getEtudiantsSansPFE() {
        List<Etudiant> etudiants = new ArrayList<>();
        String sql = "SELECT * FROM ETUDIANT WHERE idEtudiant NOT IN (SELECT idEtudiant FROM PFE)";

        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Etudiant etudiant = new Etudiant(
                        rs.getInt("idEtudiant"),
                        rs.getString("nom"),
                        rs.getString("prenom"),
                        rs.getString("email"),
                        rs.getString("classe")
                );
                etudiants.add(etudiant);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return etudiants;
    }
}