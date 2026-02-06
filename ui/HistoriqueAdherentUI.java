package ui;

import dao.GestionnaireEmprunts;
import dao.GestionnaireVentes;
import exception.DatabaseException;
import model.Emprunt;
import model.Vente;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

public class HistoriqueAdherentUI extends JFrame {

    private JTable tableEmprunts, tableVentes;
    private DefaultTableModel modelEmprunts, modelVentes;
    private String idAdherent;

    public HistoriqueAdherentUI(String idAdherent, String nomAdherent) {
        this.idAdherent = idAdherent;

        setTitle("📜 Historique de l'adhérent : " + nomAdherent);
        setSize(850, 520);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // 🔤 Titre
        JLabel titre = new JLabel("Historique de l'adhérent : " + nomAdherent, SwingConstants.CENTER);
        titre.setFont(new Font("SansSerif", Font.BOLD, 18));
        titre.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(titre, BorderLayout.NORTH);

        // 📋 Tables
        modelEmprunts = new DefaultTableModel(new String[]{"ID", "Livre", "Date Emprunt", "Date Retour"}, 0);
        tableEmprunts = new JTable(modelEmprunts);
        tableEmprunts.setRowHeight(22);

        modelVentes = new DefaultTableModel(new String[]{"ID", "Livre", "Montant (€)", "Date Vente"}, 0);
        tableVentes = new JTable(modelVentes);
        tableVentes.setRowHeight(22);

        JPanel panelTables = new JPanel(new GridLayout(2, 1, 10, 10));
        panelTables.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panelTables.add(new JScrollPane(tableEmprunts));
        panelTables.add(new JScrollPane(tableVentes));
        add(panelTables, BorderLayout.CENTER);

        // Charger les données
        chargerHistorique();
    }

    private void chargerHistorique() {
        try {
            GestionnaireEmprunts empruntDAO = new GestionnaireEmprunts();
            List<Emprunt> emprunts = empruntDAO.getTousLesEmprunts();
            modelEmprunts.setRowCount(0);
            for (Emprunt e : emprunts) {
                if (e.getIdAdherent().equals(idAdherent)) {
                    modelEmprunts.addRow(new Object[]{
                            e.getId(),
                            e.getIdLivre(),
                            e.getDateEmprunt(),
                            e.getDateRetour() == null ? "En cours" : e.getDateRetour()
                    });
                }
            }

            GestionnaireVentes venteDAO = new GestionnaireVentes();
            List<Vente> ventes = venteDAO.getToutesLesVentes();
            modelVentes.setRowCount(0);
            for (Vente v : ventes) {
                if (v.getIdAdherent().equals(idAdherent)) {
                    modelVentes.addRow(new Object[]{
                            v.getId(),
                            v.getIdLivre(),
                            String.format("%.2f", v.getMontant()),
                            v.getDateVente()
                    });
                }
            }

        } catch (DatabaseException | SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Erreur lors du chargement de l'historique : " + ex.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
}
