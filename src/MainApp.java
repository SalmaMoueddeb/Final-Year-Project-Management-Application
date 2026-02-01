import gui.*;

import javax.swing.*;
import java.awt.*;

public class MainApp extends JFrame {

    private JTabbedPane tabbedPane;

    // Palette de couleurs moderne
    private static final Color PRIMARY = new Color(67, 97, 238);
    private static final Color SECONDARY = new Color(128, 90, 213);
    private static final Color DARK = new Color(44, 62, 80);
    private static final Color LIGHT = new Color(248, 249, 250);

    public MainApp() {
        initComponents();
    }

    private void initComponents() {
        setTitle(" Gestion des Projets de Fin d'Étude (PFE)");
        setSize(1500, 850);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout(0, 0));

        add(createModernHeader(), BorderLayout.NORTH);

        JPanel mainContent = new JPanel(new BorderLayout());
        mainContent.setBackground(LIGHT);

        tabbedPane = createTabbedPane();
        mainContent.add(tabbedPane, BorderLayout.CENTER);

        add(mainContent, BorderLayout.CENTER);
        add(createModernFooter(), BorderLayout.SOUTH);
    }

    private JPanel createModernHeader() {
        JPanel header = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);

                GradientPaint gradient = new GradientPaint(
                        0, 0, PRIMARY,
                        getWidth(), 0, SECONDARY
                );
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };

        header.setPreferredSize(new Dimension(0, 100));
        header.setLayout(new BorderLayout(20, 0));
        header.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        // Titre et sous-titre
        JPanel titlePanel = new JPanel(new GridLayout(2, 1, 0, 5));
        titlePanel.setOpaque(false);

        JLabel titleLabel = new JLabel(" Système de Gestion des PFE");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel("ENSIT - Ecole Nationale Supérieure d'Ingénieurs de Tunis");
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subtitleLabel.setForeground(new Color(255, 255, 255, 200));

        titlePanel.add(titleLabel);
        titlePanel.add(subtitleLabel);

        header.add(titlePanel, BorderLayout.CENTER);

        return header;
    }

    private JTabbedPane createTabbedPane() {
        JTabbedPane tabs = new JTabbedPane(JTabbedPane.LEFT);
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabs.setBackground(LIGHT);

        // Onglets
        tabs.addTab("   Statistiques  ", new StatistiquesPanel());
        tabs.addTab("   Étudiants  ", new EtudiantPanel());
        tabs.addTab("   Encadreurs  ", new EncadreurPanel());
        tabs.addTab("   PFE  ", new PFEPanel());
        tabs.addTab("   Soutenances  ", new SoutenancePanel());
        tabs.addTab("   Consultation  ", new ConsultationPanel());

        tabs.setForeground(DARK);
        tabs.setBackground(Color.WHITE);

        return tabs;
    }

    private JPanel createModernFooter() {
        JPanel footer = new JPanel();
        footer.setBackground(DARK);
        footer.setPreferredSize(new Dimension(0, 45));
        footer.setLayout(new BorderLayout(20, 0));
        footer.setBorder(BorderFactory.createEmptyBorder(0, 30, 0, 30));

        JLabel lblCopyright = new JLabel("© 2025 - Projet Gestion PFE | Développé avec Java & MySQL");
        lblCopyright.setForeground(new Color(200, 200, 200));
        lblCopyright.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JLabel lblVersion = new JLabel("Version 1.0     ");
        lblVersion.setForeground(new Color(150, 150, 150));
        lblVersion.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        footer.add(lblCopyright, BorderLayout.WEST);
        footer.add(lblVersion, BorderLayout.EAST);

        return footer;
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            // Splash screen
            JWindow splash = createSplashScreen();
            splash.setVisible(true);

            try {
                Thread.sleep(2000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            splash.dispose();

            MainApp app = new MainApp();
            app.setVisible(true);
        });
    }

    private static JWindow createSplashScreen() {
        JWindow splash = new JWindow();
        splash.setSize(550, 350);
        splash.setLocationRelativeTo(null);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(new Color(67, 97, 238));
        panel.setBorder(BorderFactory.createLineBorder(new Color(128, 90, 213), 3));

        JLabel titleLabel = new JLabel("Gestion des PFE", JLabel.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 42));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(60, 20, 20, 20));

        JLabel loadingLabel = new JLabel("Chargement de l'application...", JLabel.CENTER);
        loadingLabel.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        loadingLabel.setForeground(Color.WHITE);

        JProgressBar progressBar = new JProgressBar();
        progressBar.setIndeterminate(true);
        progressBar.setBorder(BorderFactory.createEmptyBorder(30, 60, 60, 60));

        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(loadingLabel, BorderLayout.CENTER);
        panel.add(progressBar, BorderLayout.SOUTH);

        splash.setContentPane(panel);
        return splash;
    }
}