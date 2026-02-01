package gui;

import dao.PFEDAOMulti;
import dao.EtudiantDAO;
import dao.EncadreurDAO;
import models.PFE;
import models.Etudiant;
import models.Encadreur;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Date;
import java.util.List;
import java.util.ArrayList;

public class PFEPanel extends JPanel {
    private JTextField txtTitre, txtDescription, txtDateSoutenance;
    private JComboBox<String> comboEtat;
    private JComboBox<String> comboEtudiant;
    private JComboBox<String> comboEncadreur;
    private JComboBox<String> comboTypeEncadrement;
    private JTable table;
    private DefaultTableModel tableModel;
    private JList<String> listEncadreurs;
    private DefaultListModel<String> listModelEncadreurs;

    private PFEDAOMulti pfeDAO;
    private EtudiantDAO etudiantDAO;
    private EncadreurDAO encadreurDAO;

    private List<Etudiant> etudiants;
    private List<Encadreur> encadreurs;
    private List<Integer> selectedEncadreursIds;
    private List<String> selectedEncadreursTypes;

    private JButton btnAjouter, btnModifier, btnSupprimer, btnActualiser, btnVider;
    private JButton btnAjouterEncadreur, btnSupprimerEncadreur;

    public PFEPanel() {
        pfeDAO = new PFEDAOMulti();
        etudiantDAO = new EtudiantDAO();
        encadreurDAO = new EncadreurDAO();

        selectedEncadreursIds = new ArrayList<>();
        selectedEncadreursTypes = new ArrayList<>();

        setLayout(new BorderLayout(5, 5));
        setBackground(new Color(240, 242, 245));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel mainPanel = new JPanel(new BorderLayout(5, 5));
        mainPanel.setOpaque(false);

        JLabel titre = new JLabel("Gestion des PFE", SwingConstants.CENTER);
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
        gbc.weightx = 0.4;
        gbc.weighty = 1.0;
        centerPanel.add(createFormPanel(), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.6;
        centerPanel.add(createTablePanel(), gbc);

        mainPanel.add(centerPanel, BorderLayout.CENTER);
        add(mainPanel);

        chargerComboBoxes();
        chargerDonnees();
    }

    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(35, 68, 104), 1),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 5, 8, 5);

        JLabel formTitle = new JLabel("Informations PFE");
        formTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        formTitle.setForeground(new Color(52, 73, 94));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 0, 15, 0);
        panel.add(formTitle, gbc);

        gbc.gridwidth = 1;
        gbc.insets = new Insets(6, 5, 6, 5);

        // Titre
        gbc.gridy = 1;
        gbc.gridx = 0;
        panel.add(createStyledLabel("Titre :"), gbc);
        gbc.gridx = 1;
        txtTitre = createStyledTextField();
        panel.add(txtTitre, gbc);

        // Description
        gbc.gridy = 2;
        gbc.gridx = 0;
        panel.add(createStyledLabel("Description :"), gbc);
        gbc.gridx = 1;
        txtDescription = createStyledTextField();
        panel.add(txtDescription, gbc);

        // État
        gbc.gridy = 3;
        gbc.gridx = 0;
        panel.add(createStyledLabel("État :"), gbc);
        gbc.gridx = 1;
        String[] etats = {"En cours", "Validé", "Soutenu", "Refusé"};
        comboEtat = new JComboBox<>(etats);
        comboEtat.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        panel.add(comboEtat, gbc);

        // Date Soutenance
        gbc.gridy = 4;
        gbc.gridx = 0;
        panel.add(createStyledLabel("Date soutenance :"), gbc);
        gbc.gridx = 1;
        txtDateSoutenance = createStyledTextField();
        txtDateSoutenance.setToolTipText("Format: YYYY-MM-DD");
        panel.add(txtDateSoutenance, gbc);

        // Étudiant
        gbc.gridy = 5;
        gbc.gridx = 0;
        panel.add(createStyledLabel("Étudiant :"), gbc);
        gbc.gridx = 1;
        comboEtudiant = new JComboBox<>();
        comboEtudiant.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        panel.add(comboEtudiant, gbc);

        // Section Encadreurs
        gbc.gridy = 6;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(15, 5, 10, 5);
        JLabel encadreurTitle = new JLabel("Encadreurs du PFE");
        encadreurTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        encadreurTitle.setForeground(new Color(41, 128, 185));
        panel.add(encadreurTitle, gbc);

        // Panel ajout encadreur
        gbc.gridy = 7;
        gbc.insets = new Insets(5, 5, 5, 5);
        panel.add(createAjouterEncadreurPanel(), gbc);

        // Liste des encadreurs ajoutés
        gbc.gridy = 8;
        gbc.gridwidth = 2;
        gbc.weighty = 0.3;
        gbc.fill = GridBagConstraints.BOTH;
        panel.add(createEncadreursListPanel(), gbc);

        // Panel boutons
        gbc.gridy = 9;
        gbc.gridwidth = 2;
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(15, 5, 5, 5);
        panel.add(createButtonPanel(), gbc);

        return panel;
    }

    private JPanel createAjouterEncadreurPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(3, 3, 3, 3);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.5;
        comboEncadreur = new JComboBox<>();
        comboEncadreur.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        panel.add(comboEncadreur, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.3;
        String[] types = {"Principal", "Co-Encadreur"};
        comboTypeEncadrement = new JComboBox<>(types);
        comboTypeEncadrement.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        panel.add(comboTypeEncadrement, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0.2;
        btnAjouterEncadreur = new JButton("+");
        btnAjouterEncadreur.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnAjouterEncadreur.setBackground(new Color(46, 204, 113));
        btnAjouterEncadreur.setForeground(Color.black);
        btnAjouterEncadreur.setFocusPainted(false);
        btnAjouterEncadreur.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnAjouterEncadreur.addActionListener(e -> ajouterEncadreurAListe());
        panel.add(btnAjouterEncadreur, gbc);

        return panel;
    }

    private JPanel createEncadreursListPanel() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setOpaque(true);

        JLabel label = new JLabel("Encadreurs sélectionnés:");
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        panel.add(label, BorderLayout.NORTH);

        listModelEncadreurs = new DefaultListModel<>();
        listEncadreurs = new JList<>(listModelEncadreurs);
        listEncadreurs.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        listEncadreurs.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JScrollPane scrollPane = new JScrollPane(listEncadreurs);
        scrollPane.setPreferredSize(new Dimension(0, 100));
        panel.add(scrollPane, BorderLayout.CENTER);

        btnSupprimerEncadreur = new JButton("Retirer");
        btnSupprimerEncadreur.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        btnSupprimerEncadreur.setBackground(new Color(231, 76, 60));
        btnSupprimerEncadreur.setForeground(Color.BLACK);
        btnSupprimerEncadreur.setFocusPainted(true);
        btnSupprimerEncadreur.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSupprimerEncadreur.addActionListener(e -> retirerEncadreurDeListe());
        panel.add(btnSupprimerEncadreur, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel(new GridLayout(3, 2, 8, 8));
        panel.setOpaque(false);

        btnAjouter = createStyledButton("Créer PFE", new Color(46, 204, 113));
        btnModifier = createStyledButton("Modifier", new Color(52, 152, 219));
        btnSupprimer = createStyledButton("Supprimer", new Color(231, 76, 60));
        btnVider = createStyledButton("Vider", new Color(149, 165, 166));
        btnActualiser = createStyledButton("Actualiser", new Color(155, 89, 182));

        btnAjouter.addActionListener(e -> ajouterPFE());
        btnModifier.addActionListener(e -> modifierPFE());
        btnSupprimer.addActionListener(e -> supprimerPFE());
        btnVider.addActionListener(e -> viderChamps());
        btnActualiser.addActionListener(e -> {
            chargerComboBoxes();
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
        JPanel panel = new JPanel(new BorderLayout(2, 2));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(35, 68, 104), 1),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        JLabel tableTitle = new JLabel(" Liste des PFE");
        tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        tableTitle.setForeground(new Color(52, 73, 94));
        tableTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        panel.add(tableTitle, BorderLayout.NORTH);

        String[] columns = {"ID", "Titre", "Description", "État", "Date", "Étudiant", "Encadreurs"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(40);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionBackground(new Color(52, 152, 219));
        table.setSelectionForeground(Color.BLACK);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(52, 73, 94));
        table.getTableHeader().setForeground(Color.BLACK);
        table.getTableHeader().setPreferredSize(new Dimension(0, 40));

        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(1).setPreferredWidth(150);
        table.getColumnModel().getColumn(2).setPreferredWidth(200);
        table.getColumnModel().getColumn(6).setPreferredWidth(250);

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
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(new Color(52, 73, 94));
        return label;
    }

    private JTextField createStyledTextField() {
        JTextField field = new JTextField(15);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(35, 68, 104), 1),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)
        ));
        return field;
    }

    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(0, 35));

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

    private void ajouterEncadreurAListe() {
        if (comboEncadreur.getSelectedIndex() == -1) {
            JOptionPane.showMessageDialog(this,
                    "Veuillez sélectionner un encadreur.",
                    "Attention",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String selectedItem = comboEncadreur.getSelectedItem().toString();
        int encadreurId = Integer.parseInt(selectedItem.split(" - ")[0]);
        String type = comboTypeEncadrement.getSelectedItem().toString();

        if (selectedEncadreursIds.contains(encadreurId)) {
            JOptionPane.showMessageDialog(this,
                    "Cet encadreur est déjà ajouté.",
                    "Attention",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        selectedEncadreursIds.add(encadreurId);
        selectedEncadreursTypes.add(type);
        listModelEncadreurs.addElement(selectedItem + " (" + type + ")");
    }

    private void retirerEncadreurDeListe() {
        int selectedIndex = listEncadreurs.getSelectedIndex();
        if (selectedIndex != -1) {
            selectedEncadreursIds.remove(selectedIndex);
            selectedEncadreursTypes.remove(selectedIndex);
            listModelEncadreurs.remove(selectedIndex);
        }
    }

    private void ajouterPFE() {
        if (!validerChamps()) return;

        if (selectedEncadreursIds.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Veuillez ajouter au moins un encadreur.",
                    "Attention",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        PFE pfe = new PFE();
        pfe.setTitre(txtTitre.getText().trim());
        pfe.setDescription(txtDescription.getText().trim());
        pfe.setEtat(comboEtat.getSelectedItem().toString());

        String dateStr = txtDateSoutenance.getText().trim();
        if (!dateStr.isEmpty()) {
            pfe.setDateSoutenance(Date.valueOf(dateStr));
        }

        String etudiantItem = comboEtudiant.getSelectedItem().toString();
        int etudiantId = Integer.parseInt(etudiantItem.split(" - ")[0]);
        pfe.setIdEtudiant(etudiantId);

        if (pfeDAO.ajouter(pfe, selectedEncadreursIds, selectedEncadreursTypes)) {
            JOptionPane.showMessageDialog(this,
                    "PFE ajouté avec succès avec " + selectedEncadreursIds.size() + " encadreur(s) !",
                    "Succès",
                    JOptionPane.INFORMATION_MESSAGE);
            viderChamps();
            chargerDonnees();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Erreur lors de l'ajout du PFE.",
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void modifierPFE() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Veuillez sélectionner un PFE à modifier.",
                    "Attention",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!validerChamps()) return;

        int id = (int) tableModel.getValueAt(selectedRow, 0);
        PFE pfe = new PFE();
        pfe.setIdPFE(id);
        pfe.setTitre(txtTitre.getText().trim());
        pfe.setDescription(txtDescription.getText().trim());
        pfe.setEtat(comboEtat.getSelectedItem().toString());

        String dateStr = txtDateSoutenance.getText().trim();
        if (!dateStr.isEmpty()) {
            pfe.setDateSoutenance(Date.valueOf(dateStr));
        }

        if (pfeDAO.modifier(pfe)) {
            JOptionPane.showMessageDialog(this,
                    "PFE modifié avec succès !",
                    "Succès",
                    JOptionPane.INFORMATION_MESSAGE);
            viderChamps();
            chargerDonnees();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Erreur lors de la modification du PFE.",
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void supprimerPFE() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Veuillez sélectionner un PFE à supprimer.",
                    "Attention",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Êtes-vous sûr de vouloir supprimer ce PFE ?",
                "Confirmation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            int id = (int) tableModel.getValueAt(selectedRow, 0);
            if (pfeDAO.supprimer(id)) {
                JOptionPane.showMessageDialog(this,
                        "PFE supprimé avec succès !",
                        "Succès",
                        JOptionPane.INFORMATION_MESSAGE);
                viderChamps();
                chargerDonnees();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Erreur lors de la suppression du PFE.",
                        "Erreur",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void chargerComboBoxes() {
        etudiants = etudiantDAO.getAll();
        comboEtudiant.removeAllItems();
        for (Etudiant e : etudiants) {
            comboEtudiant.addItem(e.getIdEtudiant() + " - " + e.getNom() + " " + e.getPrenom());
        }

        encadreurs = encadreurDAO.getAll();
        comboEncadreur.removeAllItems();
        for (Encadreur e : encadreurs) {
            comboEncadreur.addItem(e.getIdEncadreur() + " - " + e.getNom() + " " + e.getPrenom());
        }
    }

    private void chargerDonnees() {
        tableModel.setRowCount(0);
        List<PFE> pfes = pfeDAO.getAll();

        for (PFE pfe : pfes) {
            tableModel.addRow(new Object[]{
                    pfe.getIdPFE(),
                    pfe.getTitre(),
                    pfe.getDescription(),
                    pfe.getEtat(),
                    pfe.getDateSoutenance() != null ? pfe.getDateSoutenance().toString() : "-",
                    pfe.getNomEtudiant(),
                    pfe.getNomEncadreur()
            });
        }
    }

    private void remplirChamps() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow != -1) {
            int pfeId = (int) tableModel.getValueAt(selectedRow, 0);

            txtTitre.setText(tableModel.getValueAt(selectedRow, 1).toString());
            txtDescription.setText(tableModel.getValueAt(selectedRow, 2).toString());
            comboEtat.setSelectedItem(tableModel.getValueAt(selectedRow, 3).toString());

            Object dateObj = tableModel.getValueAt(selectedRow, 4);
            txtDateSoutenance.setText(dateObj != null && !dateObj.equals("-") ? dateObj.toString() : "");

            String etudiantNom = tableModel.getValueAt(selectedRow, 5).toString();
            for (int i = 0; i < comboEtudiant.getItemCount(); i++) {
                if (comboEtudiant.getItemAt(i).contains(etudiantNom)) {
                    comboEtudiant.setSelectedIndex(i);
                    break;
                }
            }

            chargerEncadreursDuPFE(pfeId);
        }
    }

    private void chargerEncadreursDuPFE(int pfeId) {
        selectedEncadreursIds.clear();
        selectedEncadreursTypes.clear();
        listModelEncadreurs.clear();

        List<Encadreur> encadreursPFE = pfeDAO.getEncadreursDuPFE(pfeId);
        for (Encadreur enc : encadreursPFE) {
            selectedEncadreursIds.add(enc.getIdEncadreur());
            selectedEncadreursTypes.add("Principal"); // Type par défaut
            listModelEncadreurs.addElement(enc.getIdEncadreur() + " - " + enc.getNom() + " " + enc.getPrenom());
        }
    }

    private void viderChamps() {
        txtTitre.setText("");
        txtDescription.setText("");
        comboEtat.setSelectedIndex(0);
        txtDateSoutenance.setText("");
        if (comboEtudiant.getItemCount() > 0) comboEtudiant.setSelectedIndex(0);
        selectedEncadreursIds.clear();
        selectedEncadreursTypes.clear();
        listModelEncadreurs.clear();
        table.clearSelection();
    }

    private boolean validerChamps() {
        if (txtTitre.getText().trim().isEmpty() ||
                comboEtudiant.getSelectedIndex() == -1) {

            JOptionPane.showMessageDialog(this,
                    "⚠Veuillez remplir au moins le titre et sélectionner un étudiant.",
                    "Validation",
                    JOptionPane.WARNING_MESSAGE);
            return false;
        }

        String dateStr = txtDateSoutenance.getText().trim();
        if (!dateStr.isEmpty()) {
            try {
                Date.valueOf(dateStr);
            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(this,
                        "Format de date invalide. Utilisez: YYYY-MM-DD",
                        "Validation",
                        JOptionPane.WARNING_MESSAGE);
                return false;
            }
        }

        return true;
    }
}