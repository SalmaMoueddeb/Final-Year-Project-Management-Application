package gui;

import dao.SoutenanceDAO;
import dao.PFEDAOMulti;
import models.Soutenance;
import models.PFE;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Date;
import java.util.List;

public class SoutenancePanel extends JPanel {
    private JTextField txtDate, txtSalle, txtNote;
    private JComboBox<String> comboPFE;
    private JTable table;
    private DefaultTableModel tableModel;
    private SoutenanceDAO dao;
    private PFEDAOMulti pfeDAO;
    private List<PFE> pfes;
    private JButton btnAjouter, btnModifier, btnSupprimer, btnActualiser, btnVider;

    public SoutenancePanel() {
        dao = new SoutenanceDAO();
        pfeDAO = new PFEDAOMulti();

        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(240, 242, 245));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setOpaque(false);

        JLabel titre = new JLabel("Gestion des Soutenances", SwingConstants.CENTER);
        titre.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titre.setForeground(new Color(44, 62, 80));
        titre.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        mainPanel.add(titre, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(10, 10, 10, 10);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.35;
        gbc.weighty = 1.0;
        centerPanel.add(createFormPanel(), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.65;
        centerPanel.add(createTablePanel(), gbc);

        mainPanel.add(centerPanel, BorderLayout.CENTER);
        add(mainPanel);

        chargerPFEs();
        chargerDonnees();
    }

    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(25, 25, 25, 25)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 5, 8, 5);

        JLabel formTitle = new JLabel("Informations Soutenance");
        formTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        formTitle.setForeground(new Color(52, 73, 94));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 20, 0);
        panel.add(formTitle, gbc);

        gbc.gridwidth = 1;
        gbc.insets = new Insets(8, 5, 8, 5);

        gbc.gridy = 1;
        gbc.gridx = 0;
        panel.add(createStyledLabel("PFE :"), gbc);
        gbc.gridx = 1;
        comboPFE = new JComboBox<>();
        comboPFE.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        comboPFE.setBorder(BorderFactory.createLineBorder(new Color(35, 68, 104), 1));
        comboPFE.setBackground(Color.WHITE);
        panel.add(comboPFE, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        panel.add(createStyledLabel("Date :"), gbc);
        gbc.gridx = 1;
        txtDate = createStyledTextField();
        txtDate.setToolTipText("Format: YYYY-MM-DD");
        panel.add(txtDate, gbc);

        gbc.gridy = 3;
        gbc.gridx = 0;
        panel.add(createStyledLabel("Salle :"), gbc);
        gbc.gridx = 1;
        txtSalle = createStyledTextField();
        panel.add(txtSalle, gbc);

        gbc.gridy = 4;
        gbc.gridx = 0;
        panel.add(createStyledLabel("Note (/20) :"), gbc);
        gbc.gridx = 1;
        txtNote = createStyledTextField();
        txtNote.setToolTipText("Note sur 20");
        panel.add(txtNote, gbc);

        gbc.gridy = 5;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(25, 5, 10, 5);
        panel.add(createButtonPanel(), gbc);

        return panel;
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new GridLayout(5, 1, 10, 10));
        panel.setOpaque(false);

        btnAjouter = createStyledButton("Ajouter", new Color(46, 204, 113));
        btnModifier = createStyledButton("Modifier", new Color(52, 152, 219));
        btnSupprimer = createStyledButton("Supprimer", new Color(231, 76, 60));
        btnVider = createStyledButton("Vider", new Color(149, 165, 166));
        btnActualiser = createStyledButton("Actualiser", new Color(155, 89, 182));

        btnAjouter.addActionListener(e -> ajouterSoutenance());
        btnModifier.addActionListener(e -> modifierSoutenance());
        btnSupprimer.addActionListener(e -> supprimerSoutenance());
        btnVider.addActionListener(e -> viderChamps());
        btnActualiser.addActionListener(e -> {
            chargerPFEs();
            chargerDonnees();
        });

        panel.add(btnAjouter);
        panel.add(btnModifier);
        panel.add(btnSupprimer);
        panel.add(btnVider);
        panel.add(btnActualiser);

        return panel;
    }

    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(35, 68, 104), 1),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel tableTitle = new JLabel("Liste des Soutenances");
        tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        tableTitle.setForeground(new Color(52, 73, 94));
        tableTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        panel.add(tableTitle, BorderLayout.NORTH);

        String[] columns = {"ID", "PFE", "Date", "Salle", "Note", "État"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(35);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionBackground(new Color(52, 152, 219));
        table.setSelectionForeground(Color.BLACK);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(52, 73, 94));
        table.getTableHeader().setForeground(Color.BLACK);
        table.getTableHeader().setPreferredSize(new Dimension(0, 40));

        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        table.getColumnModel().getColumn(1).setPreferredWidth(250);
        table.getColumnModel().getColumn(2).setPreferredWidth(100);
        table.getColumnModel().getColumn(3).setPreferredWidth(100);
        table.getColumnModel().getColumn(4).setPreferredWidth(80);
        table.getColumnModel().getColumn(5).setPreferredWidth(100);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                remplirChamps();
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(35, 68, 104)));
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JLabel createStyledLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(new Color(52, 73, 94));
        return label;
    }

    private JTextField createStyledTextField() {
        JTextField field = new JTextField(15);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(189, 195, 199), 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        return field;
    }

    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(0, 40));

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

    private void ajouterSoutenance() {
        if (!validerChamps()) return;

        Soutenance soutenance = new Soutenance();

        String pfeItem = comboPFE.getSelectedItem().toString();
        int pfeId = Integer.parseInt(pfeItem.split(" - ")[0]);
        soutenance.setIdPFE(pfeId);

        soutenance.setDate(Date.valueOf(txtDate.getText().trim()));
        soutenance.setSalle(txtSalle.getText().trim());
        soutenance.setNote(Double.parseDouble(txtNote.getText().trim()));

        if (dao.ajouter(soutenance)) {
            JOptionPane.showMessageDialog(this,
                    "Soutenance ajoutée avec succès !",
                    "Succès",
                    JOptionPane.INFORMATION_MESSAGE);
            viderChamps();
            chargerDonnees();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Erreur lors de l'ajout de la soutenance.",
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void modifierSoutenance() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Veuillez sélectionner une soutenance à modifier.",
                    "Attention",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!validerChamps()) return;

        int id = (int) tableModel.getValueAt(selectedRow, 0);
        Soutenance soutenance = new Soutenance();
        soutenance.setIdSoutenance(id);

        String pfeItem = comboPFE.getSelectedItem().toString();
        int pfeId = Integer.parseInt(pfeItem.split(" - ")[0]);
        soutenance.setIdPFE(pfeId);

        soutenance.setDate(Date.valueOf(txtDate.getText().trim()));
        soutenance.setSalle(txtSalle.getText().trim());
        soutenance.setNote(Double.parseDouble(txtNote.getText().trim()));

        if (dao.modifier(soutenance)) {
            JOptionPane.showMessageDialog(this,
                    "Soutenance modifiée avec succès !",
                    "Succès",
                    JOptionPane.INFORMATION_MESSAGE);
            viderChamps();
            chargerDonnees();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Erreur lors de la modification de la soutenance.",
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void supprimerSoutenance() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Veuillez sélectionner une soutenance à supprimer.",
                    "Attention",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "🗑Êtes-vous sûr de vouloir supprimer cette soutenance ?",
                "Confirmation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            int id = (int) tableModel.getValueAt(selectedRow, 0);
            if (dao.supprimer(id)) {
                JOptionPane.showMessageDialog(this,
                        "Soutenance supprimée avec succès !",
                        "Succès",
                        JOptionPane.INFORMATION_MESSAGE);
                viderChamps();
                chargerDonnees();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Erreur lors de la suppression de la soutenance.",
                        "Erreur",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void chargerPFEs() {
        pfes = pfeDAO.getAll();
        comboPFE.removeAllItems();
        for (PFE pfe : pfes) {
            comboPFE.addItem(pfe.getIdPFE() + " - " + pfe.getTitre());
        }
    }

    private void chargerDonnees() {
        tableModel.setRowCount(0);
        List<Soutenance> soutenances = dao.getAll();

        for (Soutenance s : soutenances) {
            String pfeTitle = "N/A";
            for (PFE pfe : pfes) {
                if (pfe.getIdPFE() == s.getIdPFE()) {
                    pfeTitle = pfe.getTitre();
                    break;
                }
            }

            String etat;
            double note = s.getNote();
            if (note >= 10) {
                etat = "Validé";
            } else if (note > 0) {
                etat = "Non validé";
            } else {
                etat = "En attente";
            }

            tableModel.addRow(new Object[]{
                    s.getIdSoutenance(),
                    pfeTitle,
                    s.getDate(),
                    s.getSalle(),
                    s.getNote() > 0 ? String.format("%.2f", s.getNote()) : "-",
                    etat
            });
        }
    }

    private void remplirChamps() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow != -1) {
            String pfeTitle = tableModel.getValueAt(selectedRow, 1).toString();
            for (int i = 0; i < comboPFE.getItemCount(); i++) {
                if (comboPFE.getItemAt(i).contains(pfeTitle)) {
                    comboPFE.setSelectedIndex(i);
                    break;
                }
            }

            txtDate.setText(tableModel.getValueAt(selectedRow, 2).toString());
            txtSalle.setText(tableModel.getValueAt(selectedRow, 3).toString());

            String noteStr = tableModel.getValueAt(selectedRow, 4).toString();
            if (!noteStr.equals("-")) {
                txtNote.setText(noteStr);
            } else {
                txtNote.setText("0");
            }
        }
    }

    private void viderChamps() {
        if (comboPFE.getItemCount() > 0) comboPFE.setSelectedIndex(0);
        txtDate.setText("");
        txtSalle.setText("");
        txtNote.setText("");
        table.clearSelection();
    }

    private boolean validerChamps() {
        if (comboPFE.getSelectedIndex() == -1 ||
                txtDate.getText().trim().isEmpty() ||
                txtSalle.getText().trim().isEmpty() ||
                txtNote.getText().trim().isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Veuillez remplir tous les champs.",
                    "Validation",
                    JOptionPane.WARNING_MESSAGE);
            return false;
        }

        try {
            Date.valueOf(txtDate.getText().trim());
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this,
                    "Format de date invalide. Utilisez: YYYY-MM-DD",
                    "Validation",
                    JOptionPane.WARNING_MESSAGE);
            return false;
        }

        try {
            double note = Double.parseDouble(txtNote.getText().trim());
            if (note < 0 || note > 20) {
                JOptionPane.showMessageDialog(this,
                        "La note doit être entre 0 et 20.",
                        "Validation",
                        JOptionPane.WARNING_MESSAGE);
                return false;
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Format de note invalide.",
                    "Validation",
                    JOptionPane.WARNING_MESSAGE);
            return false;
        }

        return true;
    }
}