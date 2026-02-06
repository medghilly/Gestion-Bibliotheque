package ui;

import dao.GestionnaireEmprunts;
import dao.GestionnaireLivres;
import exception.DatabaseException;
import model.Emprunt;
import model.Livre;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class EspaceLecteurUI extends JFrame {

    private String idAdherent;
    private JFrame fenetrePrecedente;

    public EspaceLecteurUI(String idAdherent, JFrame fenetrePrecedente) {
        this.idAdherent = idAdherent;
        this.fenetrePrecedente = fenetrePrecedente;
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Espace Lecteur");
        setSize(850, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(new Color(240, 245, 249));
        setLayout(new BorderLayout());


        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(25, 73, 114));
        header.setBorder(new EmptyBorder(15, 20, 15, 20));
        JLabel titre = new JLabel("📘 Bienvenue dans l'espace lecteur", JLabel.CENTER);
        titre.setFont(new Font("SansSerif", Font.BOLD, 20));
        titre.setForeground(Color.WHITE);
        header.add(titre, BorderLayout.CENTER);

        JButton btnDeconnexion = new JButton("Déconnexion");
        btnDeconnexion.setFont(new Font("SansSerif", Font.BOLD, 13));
        btnDeconnexion.setBackground(new Color(220, 53, 69));
        btnDeconnexion.setForeground(Color.WHITE);
        btnDeconnexion.setFocusPainted(false);
        btnDeconnexion.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 35, 51)),
                new EmptyBorder(5, 15, 5, 15)
        ));
        btnDeconnexion.addActionListener(e -> {
            dispose();
            if (fenetrePrecedente != null) fenetrePrecedente.setVisible(true);
            else new LoginLecteurUI().setVisible(true);
        });
        header.add(btnDeconnexion, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);


        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(getContentPane().getBackground());
        content.setBorder(new EmptyBorder(20, 20, 20, 20));


        JPanel idPanel = new JPanel(new BorderLayout());
        idPanel.setBackground(new Color(220, 230, 240));
        idPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(25, 73, 114), 2),
                new EmptyBorder(15, 20, 15, 20)
        ));
        JLabel idLabel = new JLabel("Vous êtes connecté en tant que :");
        idLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        idLabel.setForeground(new Color(25, 73, 114));
        JLabel idValue = new JLabel(idAdherent, JLabel.CENTER);
        idValue.setFont(new Font("SansSerif", Font.BOLD, 24));
        idValue.setForeground(new Color(220, 53, 69));
        idPanel.add(idLabel, BorderLayout.NORTH);
        idPanel.add(idValue, BorderLayout.CENTER);
        content.add(idPanel);
        content.add(Box.createVerticalStrut(20));


        JLabel lblLivres = new JLabel("📚 Livres disponibles :");
        lblLivres.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblLivres.setForeground(new Color(25, 73, 114));
        content.add(lblLivres);
        content.add(Box.createVerticalStrut(10));

        JTable tableLivres = new JTable();
        try {
            List<Livre> livres = new GestionnaireLivres().getLivresDisponibles();
            DefaultTableModel modelLivres = new DefaultTableModel(new String[]{"ID", "Titre", "Auteur", "Catégorie"}, 0);
            for (Livre l : livres) {
                modelLivres.addRow(new Object[]{l.getIdentifiant(), l.getTitre(), l.getAuteur(), l.getCategorie()});
            }
            tableLivres.setModel(modelLivres);
        } catch (SQLException | DatabaseException e) {
            JOptionPane.showMessageDialog(this, "Erreur chargement livres : " + e.getMessage());
        }
        styliserTable(tableLivres);
        JScrollPane livresScroll = new JScrollPane(tableLivres);
        livresScroll.setPreferredSize(new Dimension(750, 120));
        content.add(livresScroll);
        content.add(Box.createVerticalStrut(25));


        JLabel lblHistorique = new JLabel("🔍 Historique de vos emprunts :");
        lblHistorique.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblHistorique.setForeground(new Color(25, 73, 114));
        content.add(lblHistorique);
        content.add(Box.createVerticalStrut(10));

        JTable tableHistorique = new JTable();
        try {
            List<Emprunt> emprunts = new GestionnaireEmprunts().historiqueParAdherent(idAdherent);
            DefaultTableModel modelHist = new DefaultTableModel(new String[]{"ID Livre", "Titre", "Date Emprunt", "Date Retour"}, 0);
            for (Emprunt e : emprunts) {
                modelHist.addRow(new Object[]{
                        e.getIdLivre(),
                        e.getTitreLivre(),
                        e.getDateEmprunt(),
                        e.getDateRetour() != null ? e.getDateRetour().toString() : "Non rendu"
                });
            }
            tableHistorique.setModel(modelHist);
        } catch (SQLException | DatabaseException e) {
            JOptionPane.showMessageDialog(this, "Erreur chargement historique : " + e.getMessage());
        }
        styliserTable(tableHistorique);
        JScrollPane histoScroll = new JScrollPane(tableHistorique);
        histoScroll.setPreferredSize(new Dimension(750, 100));
        content.add(histoScroll);

        JScrollPane scrollPane = new JScrollPane(content);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);

        // Footer
        JPanel footer = new JPanel();
        footer.setBackground(new Color(25, 73, 114));
        footer.setBorder(new EmptyBorder(10, 0, 10, 0));
        JLabel copy = new JLabel("© 2023 Bibliothèque - Espace Lecteur");
        copy.setForeground(Color.WHITE);
        copy.setFont(new Font("SansSerif", Font.PLAIN, 12));
        footer.add(copy);
        add(footer, BorderLayout.SOUTH);
    }

    private void styliserTable(JTable table) {
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setRowHeight(24);
        table.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 14));
        table.getTableHeader().setBackground(new Color(25, 73, 114));
        table.getTableHeader().setForeground(Color.WHITE);
 }
}
