package dao;

import models.Encadreur;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO pour la gestion des opérations CRUD sur les encadreurs
 */
public class EncadreurDAO {

    private Connection connection;

    public EncadreurDAO() {
        this.connection = DBConnection.getInstance().getConnection();
    }

    /**
     * Ajouter un nouvel encadreur
     */
    public boolean ajouter(Encadreur encadreur) {
        String sql = "INSERT INTO ENCADREUR (nom, prenom, grade, email) VALUES (?, ?, ?, ?)";

        try (PreparedStatement pst = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pst.setString(1, encadreur.getNom());
            pst.setString(2, encadreur.getPrenom());
            pst.setString(3, encadreur.getGrade());
            pst.setString(4, encadreur.getEmail());

            int rows = pst.executeUpdate();

            if (rows > 0) {
                try (ResultSet rs = pst.getGeneratedKeys()) {
                    if (rs.next()) {
                        encadreur.setIdEncadreur(rs.getInt(1));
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
     * Modifier un encadreur existant
     */
    public boolean modifier(Encadreur encadreur) {
        String sql = "UPDATE ENCADREUR SET nom=?, prenom=?, grade=?, email=? WHERE idEncadreur=?";

        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            pst.setString(1, encadreur.getNom());
            pst.setString(2, encadreur.getPrenom());
            pst.setString(3, encadreur.getGrade());
            pst.setString(4, encadreur.getEmail());
            pst.setInt(5, encadreur.getIdEncadreur());

            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Supprimer un encadreur
     */
    public boolean supprimer(int idEncadreur) {
        String sql = "DELETE FROM ENCADREUR WHERE idEncadreur=?";

        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            pst.setInt(1, idEncadreur);
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Récupérer un encadreur par son ID
     */
    public Encadreur getById(int idEncadreur) {
        String sql = "SELECT * FROM ENCADREUR WHERE idEncadreur=?";

        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            pst.setInt(1, idEncadreur);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                return new Encadreur(
                        rs.getInt("idEncadreur"),
                        rs.getString("nom"),
                        rs.getString("prenom"),
                        rs.getString("grade"),
                        rs.getString("email")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Récupérer tous les encadreurs
     */
    public List<Encadreur> getAll() {
        List<Encadreur> encadreurs = new ArrayList<>();
        String sql = "SELECT * FROM ENCADREUR ORDER BY nom, prenom";

        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                Encadreur encadreur = new Encadreur(
                        rs.getInt("idEncadreur"),
                        rs.getString("nom"),
                        rs.getString("prenom"),
                        rs.getString("grade"),
                        rs.getString("email")
                );
                encadreurs.add(encadreur);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return encadreurs;
    }

    /**
     * Rechercher des encadreurs par nom
     */
    public List<Encadreur> rechercherParNom(String nom) {
        List<Encadreur> encadreurs = new ArrayList<>();
        String sql = "SELECT * FROM ENCADREUR WHERE nom LIKE ? OR prenom LIKE ? ORDER BY nom";

        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            String pattern = "%" + nom + "%";
            pst.setString(1, pattern);
            pst.setString(2, pattern);

            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                Encadreur encadreur = new Encadreur(
                        rs.getInt("idEncadreur"),
                        rs.getString("nom"),
                        rs.getString("prenom"),
                        rs.getString("grade"),
                        rs.getString("email")
                );
                encadreurs.add(encadreur);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return encadreurs;
    }

    /**
     * Vérifier si un email existe déjà
     */
    public boolean emailExiste(String email, int idEncadreur) {
        String sql = "SELECT COUNT(*) FROM ENCADREUR WHERE email=? AND idEncadreur != ?";

        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            pst.setString(1, email);
            pst.setInt(2, idEncadreur);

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
     * Obtenir le nombre de PFE par encadreur
     */
    public int getNombrePFE(int idEncadreur) {
        String sql = "SELECT COUNT(*) FROM PFE WHERE idEncadreur=?";

        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            pst.setInt(1, idEncadreur);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }
}