package dao;

import models.PFE;
import models.Encadreur;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO PFE avec support multi-encadreurs
 */
public class PFEDAOMulti {

    private Connection connection;

    public PFEDAOMulti() {
        this.connection = DBConnection.getInstance().getConnection();
    }

    /**
     * Ajouter un PFE avec plusieurs encadreurs
     */
    public boolean ajouter(PFE pfe, List<Integer> idsEncadreurs, List<String> typesEncadrement) {
        String sqlPFE = "INSERT INTO PFE (titre, description, etat, dateSoutenance, idEtudiant) VALUES (?, ?, ?, ?, ?)";
        String sqlPFEEnc = "INSERT INTO PFE_ENCADREUR (idPFE, idEncadreur, typeEncadrement) VALUES (?, ?, ?)";

        try {
            connection.setAutoCommit(false);

            // 1. Insérer le PFE
            try (PreparedStatement pst = connection.prepareStatement(sqlPFE, Statement.RETURN_GENERATED_KEYS)) {
                pst.setString(1, pfe.getTitre());
                pst.setString(2, pfe.getDescription());
                pst.setString(3, pfe.getEtat());
                pst.setDate(4, pfe.getDateSoutenance());
                pst.setInt(5, pfe.getIdEtudiant());

                int rows = pst.executeUpdate();

                if (rows > 0) {
                    ResultSet rs = pst.getGeneratedKeys();
                    if (rs.next()) {
                        int idPFE = rs.getInt(1);
                        pfe.setIdPFE(idPFE);

                        // 2. Insérer les associations encadreurs
                        try (PreparedStatement pstEnc = connection.prepareStatement(sqlPFEEnc)) {
                            for (int i = 0; i < idsEncadreurs.size(); i++) {
                                pstEnc.setInt(1, idPFE);
                                pstEnc.setInt(2, idsEncadreurs.get(i));
                                pstEnc.setString(3, typesEncadrement.get(i));
                                pstEnc.addBatch();
                            }
                            pstEnc.executeBatch();
                        }

                        connection.commit();
                        return true;
                    }
                }
            }

            connection.rollback();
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
        return false;
    }

    /**
     * Récupérer tous les PFE avec leurs encadreurs
     */
    public List<PFE> getAll() {
        List<PFE> pfes = new ArrayList<>();
        String sql = "SELECT p.*, " +
                "CONCAT(e.nom, ' ', e.prenom) as nomEtudiant, " +
                "GROUP_CONCAT(CONCAT(enc.nom, ' ', enc.prenom, ' (', pe.typeEncadrement, ')') SEPARATOR ', ') as encadreurs " +
                "FROM PFE p " +
                "JOIN ETUDIANT e ON p.idEtudiant = e.idEtudiant " +
                "LEFT JOIN PFE_ENCADREUR pe ON p.idPFE = pe.idPFE " +
                "LEFT JOIN ENCADREUR enc ON pe.idEncadreur = enc.idEncadreur " +
                "GROUP BY p.idPFE " +
                "ORDER BY p.titre";

        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                PFE pfe = new PFE(
                        rs.getInt("idPFE"),
                        rs.getString("titre"),
                        rs.getString("description"),
                        rs.getString("etat"),
                        rs.getDate("dateSoutenance"),
                        rs.getInt("idEtudiant"),
                        0
                );
                pfe.setNomEtudiant(rs.getString("nomEtudiant"));
                pfe.setNomEncadreur(rs.getString("encadreurs"));
                pfes.add(pfe);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return pfes;
    }

    /**
     * Récupérer les encadreurs d'un PFE
     */
    public List<Encadreur> getEncadreursDuPFE(int idPFE) {
        List<Encadreur> encadreurs = new ArrayList<>();
        String sql = "SELECT e.*, pe.typeEncadrement " +
                "FROM ENCADREUR e " +
                "JOIN PFE_ENCADREUR pe ON e.idEncadreur = pe.idEncadreur " +
                "WHERE pe.idPFE = ?";

        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            pst.setInt(1, idPFE);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                Encadreur enc = new Encadreur(
                        rs.getInt("idEncadreur"),
                        rs.getString("nom"),
                        rs.getString("prenom"),
                        rs.getString("grade"),
                        rs.getString("email")
                );
                encadreurs.add(enc);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return encadreurs;
    }

    /**
     * Ajouter un encadreur à un PFE existant
     */
    public boolean ajouterEncadreur(int idPFE, int idEncadreur, String typeEncadrement) {
        String sql = "INSERT INTO PFE_ENCADREUR (idPFE, idEncadreur, typeEncadrement) VALUES (?, ?, ?)";

        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            pst.setInt(1, idPFE);
            pst.setInt(2, idEncadreur);
            pst.setString(3, typeEncadrement);

            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Retirer un encadreur d'un PFE
     */
    public boolean retirerEncadreur(int idPFE, int idEncadreur) {
        String sql = "DELETE FROM PFE_ENCADREUR WHERE idPFE=? AND idEncadreur=?";

        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            pst.setInt(1, idPFE);
            pst.setInt(2, idEncadreur);

            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Modifier un PFE
     */
    public boolean modifier(PFE pfe) {
        String sql = "UPDATE PFE SET titre=?, description=?, etat=?, dateSoutenance=? WHERE idPFE=?";

        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            pst.setString(1, pfe.getTitre());
            pst.setString(2, pfe.getDescription());
            pst.setString(3, pfe.getEtat());
            pst.setDate(4, pfe.getDateSoutenance());
            pst.setInt(5, pfe.getIdPFE());

            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Supprimer un PFE
     */
    public boolean supprimer(int idPFE) {
        String sql = "DELETE FROM PFE WHERE idPFE=?";

        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            pst.setInt(1, idPFE);
            return pst.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    /**
     * Obtenir PFE par ID
     */
    public PFE getById(int idPFE) {
        String sql = "SELECT p.*, " +
                "CONCAT(e.nom, ' ', e.prenom) as nomEtudiant, " +
                "GROUP_CONCAT(CONCAT(enc.nom, ' ', enc.prenom, ' (', pe.typeEncadrement, ')') SEPARATOR ', ') as encadreurs " +
                "FROM PFE p " +
                "JOIN ETUDIANT e ON p.idEtudiant = e.idEtudiant " +
                "LEFT JOIN PFE_ENCADREUR pe ON p.idPFE = pe.idPFE " +
                "LEFT JOIN ENCADREUR enc ON pe.idEncadreur = enc.idEncadreur " +
                "WHERE p.idPFE = ? " +
                "GROUP BY p.idPFE";

        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            pst.setInt(1, idPFE);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                PFE pfe = new PFE(
                        rs.getInt("idPFE"),
                        rs.getString("titre"),
                        rs.getString("description"),
                        rs.getString("etat"),
                        rs.getDate("dateSoutenance"),
                        rs.getInt("idEtudiant"),
                        0
                );
                pfe.setNomEtudiant(rs.getString("nomEtudiant"));
                pfe.setNomEncadreur(rs.getString("encadreurs"));
                return pfe;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /**
     * Obtenir les PFE par état
     */
    public List<PFE> getPFEParEtat(String etat) {
        List<PFE> pfes = new ArrayList<>();
        String sql = "SELECT p.*, " +
                "CONCAT(e.nom, ' ', e.prenom) as nomEtudiant, " +
                "GROUP_CONCAT(CONCAT(enc.nom, ' ', enc.prenom, ' (', pe.typeEncadrement, ')') SEPARATOR ', ') as encadreurs " +
                "FROM PFE p " +
                "JOIN ETUDIANT e ON p.idEtudiant = e.idEtudiant " +
                "LEFT JOIN PFE_ENCADREUR pe ON p.idPFE = pe.idPFE " +
                "LEFT JOIN ENCADREUR enc ON pe.idEncadreur = enc.idEncadreur " +
                "WHERE p.etat = ? " +
                "GROUP BY p.idPFE";

        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            pst.setString(1, etat);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                PFE pfe = new PFE(
                        rs.getInt("idPFE"),
                        rs.getString("titre"),
                        rs.getString("description"),
                        rs.getString("etat"),
                        rs.getDate("dateSoutenance"),
                        rs.getInt("idEtudiant"),
                        0
                );
                pfe.setNomEtudiant(rs.getString("nomEtudiant"));
                pfe.setNomEncadreur(rs.getString("encadreurs"));
                pfes.add(pfe);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return pfes;
    }

    /**
     * Obtenir les PFE sans soutenance
     */
    public List<PFE> getPFESansSoutenance() {
        List<PFE> pfes = new ArrayList<>();
        String sql = "SELECT p.*, " +
                "CONCAT(e.nom, ' ', e.prenom) as nomEtudiant " +
                "FROM PFE p " +
                "JOIN ETUDIANT e ON p.idEtudiant = e.idEtudiant " +
                "WHERE p.idPFE NOT IN (SELECT idPFE FROM SOUTENANCE) " +
                "AND p.etat = 'Validé'";

        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                PFE pfe = new PFE(
                        rs.getInt("idPFE"),
                        rs.getString("titre"),
                        rs.getString("description"),
                        rs.getString("etat"),
                        rs.getDate("dateSoutenance"),
                        rs.getInt("idEtudiant"),
                        0
                );
                pfe.setNomEtudiant(rs.getString("nomEtudiant"));
                pfes.add(pfe);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return pfes;
    }
}