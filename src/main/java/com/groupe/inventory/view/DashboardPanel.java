package com.groupe.inventory.view;

import com.groupe.inventory.controller.DashboardController;
import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.Map;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class DashboardPanel extends JPanel {

    private final DashboardController controller = new DashboardController();

    private final JLabel valeur = new JLabel("-", SwingConstants.CENTER);
    private final JLabel sousSeuil = new JLabel("-", SwingConstants.CENTER);
    private final JLabel rupture = new JLabel("-", SwingConstants.CENTER);
    private final JLabel enAttente = new JLabel("-", SwingConstants.CENTER);

    private final DefaultTableModel categories =
            modele("Catégorie", "Valeur du stock (DH)");

    private final DefaultTableModel top =
            modele("Produit", "Quantité sortie");

    public DashboardPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel cartes = new JPanel(new GridLayout(1, 4, 10, 10));
        cartes.add(carte("Valeur du stock", valeur));
        cartes.add(carte("Produits sous le seuil", sousSeuil));
        cartes.add(carte("Produits en rupture", rupture));
        cartes.add(carte("Bons en attente", enAttente));

        JPanel tableaux = new JPanel(new GridLayout(1, 2, 10, 10));
        tableaux.add(bloc("Valeur par catégorie (requête JDBC)", categories));
        tableaux.add(bloc("Top 5 des produits sortis", top));

        JButton actualiser = new JButton("Actualiser");
        JButton exporter = new JButton("Exporter les produits (CSV)");
        JButton sauvegarder = new JButton("Sauvegarder (.ser)");
        JButton restaurer = new JButton("Restaurer (.ser)");

        actualiser.addActionListener(e -> charger());
        exporter.addActionListener(e -> exporter());
        sauvegarder.addActionListener(e -> sauvegarder());
        restaurer.addActionListener(e -> restaurer());

        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        boutons.add(actualiser);
        boutons.add(exporter);
        boutons.add(sauvegarder);
        boutons.add(restaurer);

        add(cartes, BorderLayout.NORTH);
        add(tableaux, BorderLayout.CENTER);
        add(boutons, BorderLayout.SOUTH);

        charger();
    }

    private static DefaultTableModel modele(String... colonnes) {
        return new DefaultTableModel(colonnes, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
    }

    private static JPanel carte(String titre, JLabel valeur) {
        valeur.setFont(valeur.getFont().deriveFont(Font.BOLD, 20f));

        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createTitledBorder(titre));
        p.add(valeur, BorderLayout.CENTER);

        return p;
    }

    private static JPanel bloc(String titre, DefaultTableModel m) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createTitledBorder(titre));
        p.add(new JScrollPane(new JTable(m)), BorderLayout.CENTER);

        return p;
    }

    public void charger() {
        try {
            valeur.setText(String.format("%.2f DH", controller.valeurTotale()));
            sousSeuil.setText(String.valueOf(controller.nbSousSeuil()));
            rupture.setText(String.valueOf(controller.nbRupture()));
            enAttente.setText(String.valueOf(controller.nbBonsEnAttente()));

            categories.setRowCount(0);

            for (Map.Entry<String, Double> e : controller.valeurParCategorie().entrySet()) {
                categories.addRow(new Object[]{
                        e.getKey(),
                        String.format("%.2f", e.getValue())
                });
            }

            top.setRowCount(0);

            for (Map.Entry<String, Integer> e : controller.top5Sorties().entrySet()) {
                top.addRow(new Object[]{
                        e.getKey(),
                        e.getValue()
                });
            }

        } catch (RuntimeException ex) {
            erreur("Erreur de chargement : " + ex.getMessage());
        }
    }

    private File choisir(String nomParDefaut, boolean ouvrir) {
        JFileChooser fc = new JFileChooser();

        fc.setSelectedFile(new File(nomParDefaut));

        int r = ouvrir
                ? fc.showOpenDialog(this)
                : fc.showSaveDialog(this);

        return r == JFileChooser.APPROVE_OPTION
                ? fc.getSelectedFile()
                : null;
    }

    private void exporter() {
        File f = choisir("produits.csv", false);

        if (f == null) return;

        try {
            controller.exporterProduits(f.toPath());
            info("Export terminé : " + f.getName());

        } catch (IOException ex) {
            erreur("Export impossible : " + ex.getMessage());
        }
    }

    private void sauvegarder() {
        File f = choisir("produits.ser", false);

        if (f == null) return;

        try {
            controller.sauvegarder(f.toPath());
            info("Sauvegarde terminée : " + f.getName());

        } catch (IOException ex) {
            erreur("Sauvegarde impossible : " + ex.getMessage());
        }
    }

    private void restaurer() {
        File f = choisir("produits.ser", true);

        if (f == null) return;

        try {
            int n = controller.restaurer(f.toPath());
            charger();
            info(n + " produit(s) restauré(s).");

        } catch (IOException | ClassNotFoundException ex) {
            erreur("Restauration impossible : " + ex.getMessage());
        }
    }

    private void info(String m) {
        JOptionPane.showMessageDialog(
                this, m, "Information",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void erreur(String m) {
        JOptionPane.showMessageDialog(
                this, m, "Erreur",
                JOptionPane.ERROR_MESSAGE);
    }
}