package gui;

import dao.EncadreurDAO;
import models.Encadreur;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class EncadreurPanel extends JPanel {
    private JTextField txtNom, txtPrenom, txtEmail, txtgrade;
    private JTable table;
    private DefaultTableModel tableModel;
    private EncadreurDAO dao;
    private JButton btnAjouter, btnModifier, btnSupprimer, btnActualiser, btnVider;

    public EncadreurPanel() {
        dao = new EncadreurDAO();
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(240, 242, 245));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setOpaque(false);

        JLabel titre = new JLabel("Gestion des Encadreurs", SwingConstants.CENTER);
        titre.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titre.setForeground(new Color(44, 62, 79));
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

        JLabel formTitle = new JLabel("Informations Encadreur");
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
        panel.add(createStyledLabel("Nom :"), gbc);
        gbc.gridx = 1;
        txtNom = createStyledTextField();
        panel.add(txtNom, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        panel.add(createStyledLabel("Prénom :"), gbc);
        gbc.gridx = 1;
        txtPrenom = createStyledTextField();
        panel.add(txtPrenom, gbc);

        gbc.gridy = 3;
        gbc.gridx = 0;
        panel.add(createStyledLabel("Grade :"), gbc);
        gbc.gridx = 1;
        txtgrade = createStyledTextField();
        panel.add(txtgrade, gbc);


        gbc.gridy = 4;
        gbc.gridx = 0;
        panel.add(createStyledLabel("Email :"), gbc);
        gbc.gridx = 1;
        txtEmail = createStyledTextField();
        panel.add(txtEmail, gbc);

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

        btnAjouter.addActionListener(e -> ajouterEncadreur());
        btnModifier.addActionListener(e -> modifierEncadreur());
        btnSupprimer.addActionListener(e -> supprimerEncadreur());
        btnVider.addActionListener(e -> viderChamps());
        btnActualiser.addActionListener(e -> chargerDonnees());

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
                BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

        JLabel tableTitle = new JLabel("Liste des Encadreurs");
        tableTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        tableTitle.setForeground(new Color(52, 73, 94));
        tableTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        panel.add(tableTitle, BorderLayout.NORTH);

        String[] columns = {"ID", "Nom", "Prénom", "Grade", "Email"};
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

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                remplirChamps();
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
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

    private void ajouterEncadreur() {
        if (!validerChamps()) return;

        Encadreur encadreur = new Encadreur();
        encadreur.setNom(txtNom.getText().trim());
        encadreur.setPrenom(txtPrenom.getText().trim());
        encadreur.setGrade(txtgrade.getText().trim());
        encadreur.setEmail(txtEmail.getText().trim());

        if (dao.ajouter(encadreur)) {
            JOptionPane.showMessageDialog(this,
                    "Encadreur ajouté avec succès !",
                    "Succès",
                    JOptionPane.INFORMATION_MESSAGE);
            viderChamps();
            chargerDonnees();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Erreur lors de l'ajout de l'encadreur.",
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void modifierEncadreur() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Veuillez sélectionner un encadreur à modifier.",
                    "Attention",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!validerChamps()) return;

        int id = (int) tableModel.getValueAt(selectedRow, 0);
        Encadreur encadreur = new Encadreur();
        encadreur.setIdEncadreur(id);
        encadreur.setNom(txtNom.getText().trim());
        encadreur.setPrenom(txtPrenom.getText().trim());
        encadreur.setGrade(txtgrade.getText().trim());
        encadreur.setEmail(txtEmail.getText().trim());

        if (dao.modifier(encadreur)) {
            JOptionPane.showMessageDialog(this,
                    "Encadreur modifié avec succès !",
                    "Succès",
                    JOptionPane.INFORMATION_MESSAGE);
            viderChamps();
            chargerDonnees();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Erreur lors de la modification de l'encadreur.",
                    "Erreur",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void supprimerEncadreur() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                    "Veuillez sélectionner un encadreur à supprimer.",
                    "Attention",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Êtes-vous sûr de vouloir supprimer cet encadreur ?",
                "Confirmation",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            int id = (int) tableModel.getValueAt(selectedRow, 0);
            if (dao.supprimer(id)) {
                JOptionPane.showMessageDialog(this,
                        "Encadreur supprimé avec succès !",
                        "Succès",
                        JOptionPane.INFORMATION_MESSAGE);
                viderChamps();
                chargerDonnees();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Erreur lors de la suppression de l'encadreur.",
                        "Erreur",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void chargerDonnees() {
        tableModel.setRowCount(0);
        List<Encadreur> encadreurs = dao.getAll();
        for (Encadreur e : encadreurs) {
            tableModel.addRow(new Object[]{
                    e.getIdEncadreur(),
                    e.getNom(),
                    e.getPrenom(),
                    e.getGrade(),
                    e.getEmail()
            });
        }
    }

    private void remplirChamps() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow != -1) {
            txtNom.setText(tableModel.getValueAt(selectedRow, 1).toString());
            txtPrenom.setText(tableModel.getValueAt(selectedRow, 2).toString());
            txtgrade.setText(tableModel.getValueAt(selectedRow, 3).toString());
            txtEmail.setText(tableModel.getValueAt(selectedRow, 4).toString());
        }
    }

    private void viderChamps() {
        txtNom.setText("");
        txtPrenom.setText("");
        txtgrade.setText("");
        txtEmail.setText("");
        table.clearSelection();
    }

    private boolean validerChamps() {
        if (txtNom.getText().trim().isEmpty() ||
                txtPrenom.getText().trim().isEmpty() ||
                txtEmail.getText().trim().isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Veuillez remplir tous les champs obligatoires.",
                    "Validation",
                    JOptionPane.WARNING_MESSAGE);
            return false;
        }

        String email = txtEmail.getText().trim();
        if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            JOptionPane.showMessageDialog(this,
                    "Format d'email invalide.",
                    "Validation",
                    JOptionPane.WARNING_MESSAGE);
            return false;
        }

        return true;
    }
}