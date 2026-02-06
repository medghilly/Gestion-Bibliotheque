package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class LoginAdminUI extends JFrame {

    private JTextField champIdentifiant;
    private JPasswordField champPassword;

    public LoginAdminUI() {
        setTitle("Connexion Admin");
        setSize(500, 400);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        getContentPane().setBackground(new Color(240, 245, 249));
        setLayout(new BorderLayout(0, 10));

        // En-tête amélioré
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(25, 73, 114));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(25, 0, 25, 0));

        JLabel titre = new JLabel("🔐 Connexion Administrateur", JLabel.CENTER);
        titre.setFont(new Font("SansSerif", Font.BOLD, 24));
        titre.setForeground(Color.WHITE);
        headerPanel.add(titre, BorderLayout.CENTER);

        // Sous-titre informatif
        JLabel sousTitre = new JLabel("Veuillez saisir vos identifiants d'administration", JLabel.CENTER);
        sousTitre.setFont(new Font("SansSerif", Font.PLAIN, 12));
        sousTitre.setForeground(new Color(180, 180, 180));
        sousTitre.setBorder(BorderFactory.createEmptyBorder(5, 0, 0, 0));
        headerPanel.add(sousTitre, BorderLayout.SOUTH);

        add(headerPanel, BorderLayout.NORTH);

        // Formulaire amélioré
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(new Color(240, 245, 249));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(30, 50, 20, 50));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 10, 15, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Champ Identifiant
        gbc.gridx = 0; gbc.gridy = 0;
        JLabel labelIdentifiant = new JLabel("Identifiant :");
        labelIdentifiant.setFont(new Font("SansSerif", Font.BOLD, 14));
        labelIdentifiant.setForeground(new Color(60, 60, 60));
        mainPanel.add(labelIdentifiant, gbc);

        champIdentifiant = new JTextField();
        champIdentifiant.setFont(new Font("SansSerif", Font.PLAIN, 14));
        champIdentifiant.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        champIdentifiant.setBackground(Color.WHITE);
        gbc.gridx = 1; gbc.gridy = 0;
        gbc.weightx = 1.0;
        mainPanel.add(champIdentifiant, gbc);

        // Champ Mot de passe
        gbc.gridx = 0; gbc.gridy = 1;
        JLabel labelPassword = new JLabel("Mot de passe :");
        labelPassword.setFont(new Font("SansSerif", Font.BOLD, 14));
        labelPassword.setForeground(new Color(60, 60, 60));
        mainPanel.add(labelPassword, gbc);

        champPassword = new JPasswordField();
        champPassword.setFont(new Font("SansSerif", Font.PLAIN, 14));
        champPassword.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        champPassword.setBackground(Color.WHITE);
        gbc.gridx = 1; gbc.gridy = 1;
        mainPanel.add(champPassword, gbc);

        // Ajout d'un espace et d'un bouton "mot de passe oublié"
        gbc.gridx = 1; gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.LINE_END;
        JButton btnForgotPassword = new JButton("Mot de passe oublié ?");
        btnForgotPassword.setFont(new Font("SansSerif", Font.PLAIN, 11));
        btnForgotPassword.setForeground(new Color(100, 100, 100));
        btnForgotPassword.setContentAreaFilled(false);
        btnForgotPassword.setBorderPainted(false);
        btnForgotPassword.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnForgotPassword.addActionListener(e -> {
            JOptionPane.showMessageDialog(this,
                    "Veuillez contacter le super administrateur",
                    "Mot de passe oublié",
                    JOptionPane.INFORMATION_MESSAGE);
        });
        mainPanel.add(btnForgotPassword, gbc);

        add(mainPanel, BorderLayout.CENTER);

        // Bouton connexion (couleur conservée)
        JButton btnConnexion = new JButton("Connexion Admin");
        styleButton(btnConnexion, new Color(76, 175, 80));
        btnConnexion.addActionListener(e -> verifierAdmin());

        // Activation de la touche Entrée
        getRootPane().setDefaultButton(btnConnexion);

        JPanel btnPanel = new JPanel();
        btnPanel.setBackground(mainPanel.getBackground());
        btnPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        btnPanel.add(btnConnexion);
        add(btnPanel, BorderLayout.SOUTH);
    }

    private void verifierAdmin() {
        String username = champIdentifiant.getText().trim();
        String password = new String(champPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Veuillez remplir tous les champs",
                    "Champs requis",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try (Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/biblio", "root", "");
             PreparedStatement stmt = con.prepareStatement("SELECT * FROM admin WHERE username=? AND password=?")) {

            stmt.setString(1, username);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                JOptionPane.showMessageDialog(this,
                        "Authentification réussie. Bienvenue Admin " + username + " !",
                        "Connexion",
                        JOptionPane.INFORMATION_MESSAGE);
                new AccueilBibliothequeUI(this).setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Identifiants incorrects. Veuillez réessayer.",
                        "Authentification échouée",
                        JOptionPane.ERROR_MESSAGE);
                champPassword.setText("");
                champIdentifiant.requestFocus();
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Erreur de connexion à la base de données: " + e.getMessage(),
                    "Erreur système",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void styleButton(JButton button, Color color) {
        button.setFont(new Font("SansSerif", Font.BOLD, 14));
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color.darker()),
                BorderFactory.createEmptyBorder(8, 25, 8, 25)
        ));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) {
                button.setBackground(color.brighter());
            }
            public void mouseExited(java.awt.event.MouseEvent e) {
                button.setBackground(color);
            }
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            LoginAdminUI frame = new LoginAdminUI();
            frame.setVisible(true);
     });
   }
}
