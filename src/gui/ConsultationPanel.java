package gui;

import util.DBConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ConsultationPanel extends JPanel {
    private JTable tablePFEs;
    private JTable tableEncadreurs;
    private DefaultTableModel modelPFEs;
    private DefaultTableModel modelEncadreurs;
    private JButton btnActualiser;

    public ConsultationPanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(240, 242, 245));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel titre = new JLabel("Consultation des PFE et Encadreurs", SwingConstants.CENTER);
        titre.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titre.setForeground(new Color(35, 68, 104));
        titre.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        add(titre, BorderLayout.NORTH);

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        splitPane.setDividerLocation(350);
        splitPane.setResizeWeight(0.5);
        splitPane.setOneTouchExpandable(true);
        splitPane.setDividerSize(8);

        splitPane.setTopComponent(createPFEPanel());
        splitPane.setBottomComponent(createEncadreursPanel());

        add(splitPane, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        bottomPanel.setOpaque(false);

        btnActualiser = createStyledButton("Actualiser les données", new Color(52, 152, 219));
        btnActualiser.setPreferredSize(new Dimension(250, 45));
        btnActualiser.addActionListener(e -> chargerDonnees());
        bottomPanel.add(btnActualiser);

        add(bottomPanel, BorderLayout.SOUTH);

        chargerDonnees();
    }

    private JPanel createPFEPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(2, 43, 83), 2),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel sectionTitle = new JLabel("Étudiants et leurs PFE");
        sectionTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        sectionTitle.setForeground(new Color(41, 128, 185));
        sectionTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        panel.add(sectionTitle, BorderLayout.NORTH);

        String[] columnsPFE = {
                "ID", "Titre", "État", "Étudiant", "Email", "Classe",
                "Encadreurs", "Date Soutenance", "Salle", "Note"
        };

        modelPFEs = new DefaultTableModel(columnsPFE, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablePFEs = new JTable(modelPFEs);
        tablePFEs.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tablePFEs.setRowHeight(40);
        tablePFEs.setSelectionBackground(new Color(52, 152, 219));
        tablePFEs.setSelectionForeground(Color.BLACK);
        tablePFEs.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        tablePFEs.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tablePFEs.getTableHeader().setBackground(new Color(52, 73, 94));
        tablePFEs.getTableHeader().setForeground(Color.BLACK);
        tablePFEs.getTableHeader().setPreferredSize(new Dimension(0, 40));

        tablePFEs.getColumnModel().getColumn(0).setPreferredWidth(50);
        tablePFEs.getColumnModel().getColumn(1).setPreferredWidth(200);
        tablePFEs.getColumnModel().getColumn(2).setPreferredWidth(80);
        tablePFEs.getColumnModel().getColumn(3).setPreferredWidth(120);
        tablePFEs.getColumnModel().getColumn(4).setPreferredWidth(150);
        tablePFEs.getColumnModel().getColumn(5).setPreferredWidth(80);
        tablePFEs.getColumnModel().getColumn(6).setPreferredWidth(250);
        tablePFEs.getColumnModel().getColumn(7).setPreferredWidth(100);
        tablePFEs.getColumnModel().getColumn(8).setPreferredWidth(80);
        tablePFEs.getColumnModel().getColumn(9).setPreferredWidth(60);

        JScrollPane scrollPane = new JScrollPane(tablePFEs);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(35, 96, 142)));
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createEncadreursPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(35, 68, 104), 2),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel sectionTitle = new JLabel("Encadreurs et leurs PFE");
        sectionTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        sectionTitle.setForeground(new Color(142, 100, 161, 255));
        sectionTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        panel.add(sectionTitle, BorderLayout.NORTH);

        String[] columnsEncadreurs = {
                "ID", "Nom Complet", "Grade", "Email",
                "Nombre de PFE"
        };

        modelEncadreurs = new DefaultTableModel(columnsEncadreurs, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tableEncadreurs = new JTable(modelEncadreurs);
        tableEncadreurs.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tableEncadreurs.setRowHeight(45);
        tableEncadreurs.setSelectionBackground(new Color(142, 100, 161));
        tableEncadreurs.setSelectionForeground(Color.BLACK);
        tableEncadreurs.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);

        tableEncadreurs.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tableEncadreurs.getTableHeader().setBackground(new Color(52, 73, 94));
        tableEncadreurs.getTableHeader().setForeground(Color.BLACK);
        tableEncadreurs.getTableHeader().setPreferredSize(new Dimension(0, 40));

        tableEncadreurs.getColumnModel().getColumn(0).setPreferredWidth(50);
        tableEncadreurs.getColumnModel().getColumn(1).setPreferredWidth(150);
        tableEncadreurs.getColumnModel().getColumn(2).setPreferredWidth(150);
        tableEncadreurs.getColumnModel().getColumn(3).setPreferredWidth(180);
        tableEncadreurs.getColumnModel().getColumn(4).setPreferredWidth(100);


        JScrollPane scrollPane = new JScrollPane(tableEncadreurs);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(35, 68, 104)));
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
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

    private void chargerDonnees() {
        chargerPFEs();
        chargerEncadreurs();
    }

    private void chargerPFEs() {
        modelPFEs.setRowCount(0);

        String query = "SELECT * FROM vue_consultation_pfe ORDER BY titre";

        try {
            Connection conn = DBConnection.getInstance().getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);

            while (rs.next()) {
                int id = rs.getInt("idPFE");
                String titre = rs.getString("titre");
                String etat = rs.getString("etat");
                String etudiant = rs.getString("etudiant");
                String email = rs.getString("etudiant");
                String classe = rs.getString("classe");
                String encadreurs = rs.getString("encadreurs");
                if (encadreurs == null) encadreurs = "Aucun encadreur";

                Date dateSoutenance = rs.getDate("date_soutenance");
                String dateStr = dateSoutenance != null ? dateSoutenance.toString() : "-";

                String salle = rs.getString("salle");
                if (salle == null) salle = "-";

                double note = rs.getDouble("note");
                String noteStr = note > 0 ? String.format("%.2f", note) : "-";

                modelPFEs.addRow(new Object[]{
                        id, titre, etat, etudiant, email, classe,
                        encadreurs, dateStr, salle, noteStr
                });
            }

            rs.close();
            stmt.close();

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Erreur lors du chargement des PFE:\n" + e.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void chargerEncadreurs() {
        modelEncadreurs.setRowCount(0);

        String query = "SELECT * FROM vue_consultation_encadreurs ORDER BY encadreur";

        try {
            Connection conn = DBConnection.getInstance().getConnection();
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(query);

            while (rs.next()) {
                int id = rs.getInt("idEncadreur");
                String nomComplet = rs.getString("encadreur");
                String grade = rs.getString("grade");
                String email = rs.getString("email");

                int nbPFE = rs.getInt("nombre_pfe");

                modelEncadreurs.addRow(new Object[]{
                        id, nomComplet, grade, email, nbPFE
                });
            }

            rs.close();
            stmt.close();

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,
                    "Erreur lors du chargement des encadreurs:\n" + e.getMessage(),
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}