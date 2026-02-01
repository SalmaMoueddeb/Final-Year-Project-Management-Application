package gui;

import util.DBConnection;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class StatistiquesPanel extends JPanel {
    private JLabel lblTotalEtudiants, lblTotalEncadreurs, lblTotalPFE, lblTotalSoutenances;
    private JLabel lblPFEEnCours, lblPFEValides, lblPFESoutenus, lblPFERefuses;
    private JLabel lblSoutenancesValidees, lblSoutenancesEchouees;
    private JLabel lblMoyenneGenerale, lblMeilleurNote;
    private JButton btnActualiser;

    public StatistiquesPanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(240, 242, 245));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titre = new JLabel(" Tableau de Bord - Statistiques", SwingConstants.CENTER);
        titre.setFont(new Font("Segoe UI", Font.BOLD, 32));
        titre.setForeground(new Color(35, 96, 142));
        titre.setBorder(BorderFactory.createEmptyBorder(10, 0, 20, 0));
        add(titre, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(10, 10, 10, 10);

        // Ligne 1: Statistiques générales
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        centerPanel.add(createStatCard(" Total Étudiants", "0",
                new Color(52, 152, 219), lblTotalEtudiants = new JLabel("0")), gbc);

        gbc.gridx = 1;
        centerPanel.add(createStatCard(" Total Encadreurs", "0",
                new Color(155, 89, 182), lblTotalEncadreurs = new JLabel("0")), gbc);

        gbc.gridx = 2;
        centerPanel.add(createStatCard(" Total PFE", "0",
                new Color(46, 204, 113), lblTotalPFE = new JLabel("0")), gbc);

        gbc.gridx = 3;
        centerPanel.add(createStatCard(" Total Soutenances", "0",
                new Color(241, 196, 15), lblTotalSoutenances = new JLabel("0")), gbc);

        // Ligne 2: Statut des PFE
        gbc.gridx = 0;
        gbc.gridy = 1;
        centerPanel.add(createStatCard(" PFE En Cours", "0",
                new Color(52, 152, 219), lblPFEEnCours = new JLabel("0")), gbc);

        gbc.gridx = 1;
        centerPanel.add(createStatCard(" PFE Validés", "0",
                new Color(46, 204, 113), lblPFEValides = new JLabel("0")), gbc);

        gbc.gridx = 2;
        centerPanel.add(createStatCard(" PFE Soutenus", "0",
                new Color(26, 188, 156), lblPFESoutenus = new JLabel("0")), gbc);

        gbc.gridx = 3;
        centerPanel.add(createStatCard(" PFE Refusés", "0",
                new Color(231, 76, 60), lblPFERefuses = new JLabel("0")), gbc);

        // Ligne 3: Statistiques des soutenances
        gbc.gridx = 0;
        gbc.gridy = 2;
        centerPanel.add(createStatCard("Soutenances Validées", "0",
                new Color(39, 174, 96), lblSoutenancesValidees = new JLabel("0")), gbc);

        gbc.gridx = 1;
        centerPanel.add(createStatCard("Soutenances Échouées", "0",
                new Color(231, 76, 60), lblSoutenancesEchouees = new JLabel("0")), gbc);

        gbc.gridx = 2;
        centerPanel.add(createStatCard("Moyenne Générale", "0.00",
                new Color(52, 152, 219), lblMoyenneGenerale = new JLabel("0.00")), gbc);

        gbc.gridx = 3;
        centerPanel.add(createStatCard("Meilleure Note", "0.00",
                new Color(243, 156, 18), lblMeilleurNote = new JLabel("0.00")), gbc);

        add(centerPanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bottomPanel.setOpaque(false);

        btnActualiser = createStyledButton("Actualiser les Statistiques", new Color(52, 152, 219));
        btnActualiser.setPreferredSize(new Dimension(300, 50));
        btnActualiser.addActionListener(e -> chargerStatistiques());
        bottomPanel.add(btnActualiser);

        add(bottomPanel, BorderLayout.SOUTH);

        chargerStatistiques();
    }

    private JPanel createStatCard(String titre, String valeur, Color couleur, JLabel lblValeur) {
        JPanel card = new JPanel(new BorderLayout(10, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(couleur, 3),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        JLabel lblTitre = new JLabel(titre, SwingConstants.CENTER);
        lblTitre.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitre.setForeground(new Color(11, 37, 64));
        card.add(lblTitre, BorderLayout.NORTH);

        lblValeur.setText(valeur);
        lblValeur.setFont(new Font("Segoe UI", Font.BOLD, 48));
        lblValeur.setForeground(couleur);
        lblValeur.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(lblValeur, BorderLayout.CENTER);

        return card;
    }

    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 16));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(color.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color);
            }
        });

        return button;
    }

    private void chargerStatistiques() {
        try {
            Connection conn = DBConnection.getInstance().getConnection();

            // Total étudiants
            String query1 = "SELECT COUNT(*) as total FROM ETUDIANT";
            Statement stmt1 = conn.createStatement();
            ResultSet rs1 = stmt1.executeQuery(query1);
            if (rs1.next()) {
                lblTotalEtudiants.setText(String.valueOf(rs1.getInt("total")));
            }
            rs1.close();
            stmt1.close();

            // Total encadreurs
            String query2 = "SELECT COUNT(*) as total FROM ENCADREUR";
            Statement stmt2 = conn.createStatement();
            ResultSet rs2 = stmt2.executeQuery(query2);
            if (rs2.next()) {
                lblTotalEncadreurs.setText(String.valueOf(rs2.getInt("total")));
            }
            rs2.close();
            stmt2.close();

            // Total PFE
            String query3 = "SELECT COUNT(*) as total FROM PFE";
            Statement stmt3 = conn.createStatement();
            ResultSet rs3 = stmt3.executeQuery(query3);
            if (rs3.next()) {
                lblTotalPFE.setText(String.valueOf(rs3.getInt("total")));
            }
            rs3.close();
            stmt3.close();

            // Total soutenances
            String query4 = "SELECT COUNT(*) as total FROM SOUTENANCE";
            Statement stmt4 = conn.createStatement();
            ResultSet rs4 = stmt4.executeQuery(query4);
            if (rs4.next()) {
                lblTotalSoutenances.setText(String.valueOf(rs4.getInt("total")));
            }
            rs4.close();
            stmt4.close();

            // PFE par état
            String query5 = "SELECT etat, COUNT(*) as nombre FROM PFE GROUP BY etat";
            Statement stmt5 = conn.createStatement();
            ResultSet rs5 = stmt5.executeQuery(query5);

            int enCours = 0, valides = 0, soutenus = 0, refuses = 0;
            while (rs5.next()) {
                String etat = rs5.getString("etat");
                int nombre = rs5.getInt("nombre");

                if (etat.equalsIgnoreCase("En cours")) {
                    enCours = nombre;
                } else if (etat.equalsIgnoreCase("Validé")) {
                    valides = nombre;
                } else if (etat.equalsIgnoreCase("Soutenu")) {
                    soutenus = nombre;
                } else if (etat.equalsIgnoreCase("Refusé")) {
                    refuses = nombre;
                }
            }
            lblPFEEnCours.setText(String.valueOf(enCours));
            lblPFEValides.setText(String.valueOf(valides));
            lblPFESoutenus.setText(String.valueOf(soutenus));
            lblPFERefuses.setText(String.valueOf(refuses));
            rs5.close();
            stmt5.close();

            // Statistiques des soutenances
            String query6 = "SELECT " +
                    "SUM(CASE WHEN note >= 10 THEN 1 ELSE 0 END) as validees, " +
                    "SUM(CASE WHEN note > 0 AND note < 10 THEN 1 ELSE 0 END) as echouees, " +
                    "AVG(CASE WHEN note > 0 THEN note END) as moyenne, " +
                    "MAX(note) as meilleure " +
                    "FROM SOUTENANCE";

            Statement stmt6 = conn.createStatement();
            ResultSet rs6 = stmt6.executeQuery(query6);

            if (rs6.next()) {
                lblSoutenancesValidees.setText(String.valueOf(rs6.getInt("validees")));
                lblSoutenancesEchouees.setText(String.valueOf(rs6.getInt("echouees")));

                double moyenne = rs6.getDouble("moyenne");
                lblMoyenneGenerale.setText(moyenne > 0 ? String.format("%.2f", moyenne) : "0.00");

                double meilleure = rs6.getDouble("meilleure");
                lblMeilleurNote.setText(meilleure > 0 ? String.format("%.2f", meilleure) : "0.00");
            }
            rs6.close();
            stmt6.close();

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Erreur lors du chargement des statistiques:\n" + e.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}