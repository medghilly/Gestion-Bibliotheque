package ui;

import javax.swing.*;
import java.awt.*;

public class AccueilBibliothequeUI extends JFrame {

    private JFrame fenetrePrecedente;

    public AccueilBibliothequeUI(JFrame fenetrePrecedente) {
        this.fenetrePrecedente = fenetrePrecedente;
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Système de Gestion de Bibliothèque");
        setSize(1000, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(240, 245, 249));


        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(25, 73, 114));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel titre = new JLabel("📖 Système de Gestion de Bibliothèque", SwingConstants.CENTER);
        titre.setFont(new Font("SansSerif", Font.BOLD, 24));
        titre.setForeground(Color.WHITE);
        headerPanel.add(titre, BorderLayout.CENTER);


        JButton deconnexionBtn = new JButton("Déconnexion");
        deconnexionBtn.setFont(new Font("SansSerif", Font.BOLD, 14));
        deconnexionBtn.setBackground(new Color(220, 53, 69)); // Rouge
        deconnexionBtn.setForeground(Color.WHITE);
        deconnexionBtn.setFocusPainted(false);
        deconnexionBtn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 35, 51), 1),
                BorderFactory.createEmptyBorder(5, 15, 5, 15)
        ));
        deconnexionBtn.addActionListener(e -> {
            dispose();
            if (fenetrePrecedente != null) {
                fenetrePrecedente.setVisible(true);
            } else {
                new LoginAdminUI().setVisible(true); // Fallback
            }
        });
        headerPanel.add(deconnexionBtn, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);


        JTabbedPane onglets = new JTabbedPane();
        onglets.setFont(new Font("SansSerif", Font.PLAIN, 14));
        onglets.setBackground(new Color(240, 245, 249));
        onglets.setForeground(new Color(25, 73, 114));
        onglets.setBorder(BorderFactory.createEmptyBorder());
        UIManager.put("TabbedPane.selected", new Color(207, 226, 243));
        UIManager.put("TabbedPane.borderHightlightColor", new Color(25, 73, 114));

        onglets.addTab("📚 Livres", new GestionLivresUI());
        onglets.addTab("🧍 Adhérents", new GestionAdherentsUI());
        onglets.addTab("🔁 Emprunts", new GestionEmpruntsUI());
        onglets.addTab("💰 Ventes", new GestionVentesUI());
        onglets.addTab("📊 Statistiques", new StatistiquesUI());

        JPanel panelOnglets = new JPanel(new BorderLayout());
        panelOnglets.setBackground(new Color(240, 245, 249));
        panelOnglets.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel shadowPanel = new JPanel(new BorderLayout());
        shadowPanel.setBackground(Color.WHITE);
        shadowPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 1, new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        shadowPanel.add(onglets, BorderLayout.CENTER);

        panelOnglets.add(shadowPanel, BorderLayout.CENTER);
        add(panelOnglets, BorderLayout.CENTER);


        JPanel footerPanel = new JPanel();
        footerPanel.setBackground(new Color(25, 73, 114));
        footerPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        JLabel footerText = new JLabel("© 2025 Bibliothèque - Tous droits réservés");
        footerText.setForeground(Color.WHITE);
        footerText.setFont(new Font("SansSerif", Font.PLAIN, 12));
        footerPanel.add(footerText);
        add(footerPanel, BorderLayout.SOUTH);
    }
}
