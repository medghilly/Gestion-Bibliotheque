package ui;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class LoginLecteurUI extends JFrame {

    private JTextField champEmail;
    private JPasswordField champCodeSecret;

    public LoginLecteurUI() {
        setTitle("Connexion Lecteur");
        setSize(500, 370);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        getContentPane().setBackground(new Color(240, 245, 249));
        setLayout(new BorderLayout(0, 10));

        // En-tête
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(25, 73, 114));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(25, 0, 25, 0));

        JLabel titre = new JLabel("📘 Connexion à l'Espace Lecteur", JLabel.CENTER);
        titre.setFont(new Font("SansSerif", Font.BOLD, 24));
        titre.setForeground(Color.WHITE);
        headerPanel.add(titre, BorderLayout.CENTER);

        JLabel sousTitre = new JLabel("Veuillez saisir votre email et votre code secret", JLabel.CENTER);
        sousTitre.setFont(new Font("SansSerif", Font.PLAIN, 12));
        sousTitre.setForeground(new Color(180, 180, 180));
        sousTitre.setBorder(BorderFactory.createEmptyBorder(5, 0, 0, 0));
        headerPanel.add(sousTitre, BorderLayout.SOUTH);

        add(headerPanel, BorderLayout.NORTH);

        // Panel principal
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(getContentPane().getBackground());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(30, 50, 20, 50));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 10, 15, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Email
        gbc.gridx = 0; gbc.gridy = 0;
        JLabel labelEmail = new JLabel("Email :");
        labelEmail.setFont(new Font("SansSerif", Font.BOLD, 14));
        labelEmail.setForeground(new Color(60, 60, 60));
        mainPanel.add(labelEmail, gbc);

        champEmail = new JTextField();
        champEmail.setFont(new Font("SansSerif", Font.PLAIN, 14));
        champEmail.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        champEmail.setBackground(Color.WHITE);
        champEmail.setForeground(new Color(150, 150, 150));
        champEmail.setText("exemple@domaine.com");

        champEmail.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent evt) {
                if (champEmail.getText().equals("exemple@domaine.com")) {
                    champEmail.setText("");
                    champEmail.setForeground(Color.BLACK);
                }
            }
            public void focusLost(java.awt.event.FocusEvent evt) {
                if (champEmail.getText().isEmpty()) {
                    champEmail.setForeground(new Color(150, 150, 150));
                    champEmail.setText("exemple@domaine.com");
                }
            }
        });

        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 1.0;
        mainPanel.add(champEmail, gbc);

        // Code secret
        gbc.gridx = 0; gbc.gridy = 1;
        JLabel labelCode = new JLabel("Code secret (4 chiffres) :");
        labelCode.setFont(new Font("SansSerif", Font.BOLD, 14));
        labelCode.setForeground(new Color(60, 60, 60));
        mainPanel.add(labelCode, gbc);

        champCodeSecret = new JPasswordField();
        champCodeSecret.setFont(new Font("SansSerif", Font.PLAIN, 14));
        champCodeSecret.setEchoChar('*');
        champCodeSecret.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        champCodeSecret.setBackground(Color.WHITE);

        gbc.gridx = 1; gbc.gridy = 1;
        mainPanel.add(champCodeSecret, gbc);

        add(mainPanel, BorderLayout.CENTER);

        // Bouton connexion
        JButton btnConnexion = new JButton("Connexion Lecteur");
        styleButton(btnConnexion, new Color(41, 121, 255));
        btnConnexion.addActionListener(e -> verifierLecteur());

        getRootPane().setDefaultButton(btnConnexion);
        JPanel btnPanel = new JPanel();
        btnPanel.setBackground(mainPanel.getBackground());
        btnPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        btnPanel.add(btnConnexion);
        add(btnPanel, BorderLayout.SOUTH);
    }

    private void verifierLecteur() {
        String email = champEmail.getText().trim();
        String code = new String(champCodeSecret.getPassword());

        if (email.isEmpty() || email.equals("exemple@domaine.com") || code.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez saisir un email et un code secret", "Champs requis", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!code.matches("\\d{4}")) {
            JOptionPane.showMessageDialog(this, "Le code secret doit contenir exactement 4 chiffres.", "Code invalide", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/biblio", "root", "");
            String sql = "SELECT * FROM adherents WHERE email = ? AND code_secret = ?";
            PreparedStatement stmt = con.prepareStatement(sql);
            stmt.setString(1, email);
            stmt.setString(2, code);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String idAdherent = rs.getString("id");
                String nom = rs.getString("nom");
                JOptionPane.showMessageDialog(this, "Bienvenue " + nom + " !");
                new EspaceLecteurUI(idAdherent, this).setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Email ou code incorrect.", "Erreur", JOptionPane.ERROR_MESSAGE);
            }

            rs.close();
            stmt.close();
            con.close();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Erreur : " + ex.getMessage(), "Erreur système", JOptionPane.ERROR_MESSAGE);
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
            LoginLecteurUI frame = new LoginLecteurUI();
            frame.setVisible(true);
   });
}
}
