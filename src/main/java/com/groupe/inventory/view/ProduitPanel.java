package com.groupe.inventory.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import com.groupe.inventory.controller.ProduitController;
import com.groupe.inventory.model.Categorie;
import com.groupe.inventory.model.Produit;

public class ProduitPanel extends JPanel {
    private final ProduitController controller = new ProduitController();
    private List<Produit> affiches = new ArrayList<>();

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Nom", "Catégorie", "Prix (DH)", "Quantité",
                    "Seuil min", "Fournisseur", "Détails"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
        @Override public Class<?> getColumnClass(int c) {
            return getRowCount() > 0 && getValueAt(0, c) != null
                    ? getValueAt(0, c).getClass() : Object.class;
        }
    };
    private final JTable table = new JTable(model);
    private final JTextField champRecherche = new JTextField(18);
    private final JComboBox<String> filtre = new JComboBox<>();

    public ProduitPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        filtre.addItem("Toutes");
        for (Categorie c : Categorie.values()) filtre.addItem(c.name());
        JButton rechercher = new JButton("Rechercher");
        rechercher.addActionListener(e -> charger());
        champRecherche.addActionListener(e -> charger());
        filtre.addActionListener(e -> charger());

        JPanel haut = new JPanel(new FlowLayout(FlowLayout.LEFT));
        haut.add(new JLabel("Nom :"));
        haut.add(champRecherche);
        haut.add(new JLabel("Catégorie :"));
        haut.add(filtre);
        haut.add(rechercher);

        table.setAutoCreateRowSorter(true);
        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        DefaultTableCellRenderer rouge = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel,
                                                           boolean foc, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                int i = t.convertRowIndexToModel(row);
                if (!sel && i < affiches.size()) {
                    c.setForeground(affiches.get(i).estSousSeuil() ? Color.RED : Color.BLACK);
                }
                return c;
            }
        };
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(rouge);
        }

        JButton ajouter = new JButton("Ajouter");
        JButton modifier = new JButton("Modifier");
        JButton supprimer = new JButton("Supprimer");
        JButton actualiser = new JButton("Actualiser");
        ajouter.addActionListener(e -> ouvrirFormulaire(null));
        modifier.addActionListener(e -> {
            Produit p = selection();
            if (p != null) ouvrirFormulaire(p);
        });
        supprimer.addActionListener(e -> supprimer());
        actualiser.addActionListener(e -> charger());

        JPanel bas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bas.add(ajouter);
        bas.add(modifier);
        bas.add(supprimer);
        bas.add(actualiser);
        bas.add(new JLabel("   (en rouge : stock sous le seuil minimum)"));

        add(haut, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bas, BorderLayout.SOUTH);
        charger();
    }

    public void charger() {
        String choix = (String) filtre.getSelectedItem();
        Categorie cat = (choix == null || "Toutes".equals(choix)) ? null : Categorie.valueOf(choix);
        try {
            affiches = controller.lister(champRecherche.getText(), cat);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Erreur de chargement : " + ex.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }
        model.setRowCount(0);
        for (Produit p : affiches) {
            model.addRow(new Object[]{p.getId(), p.getNom(), p.getCategorie(), p.getPrix(),
                    p.getQuantite(), p.getSeuilMin(),
                    p.getFournisseur() == null ? "" : p.getFournisseur().getNom(),
                    p.getDetails()});
        }
    }

    private Produit selection() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Sélectionnez d'abord un produit.",
                    "Information", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        return affiches.get(table.convertRowIndexToModel(row));
    }

    private void ouvrirFormulaire(Produit existant) {
        ProduitDialog d = new ProduitDialog(SwingUtilities.getWindowAncestor(this),
                controller, existant);
        d.setVisible(true);
        if (d.isEnregistre()) charger();
    }

    private void supprimer() {
        Produit p = selection();
        if (p == null) return;
        int r = JOptionPane.showConfirmDialog(this,
                "Supprimer le produit « " + p.getNom() + " » ?", "Confirmation",
                JOptionPane.YES_NO_OPTION);
        if (r != JOptionPane.YES_OPTION) return;
        try {
            controller.supprimer(p.getId());
            charger();
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this,
                    "Suppression impossible (produit utilisé ailleurs ?).",
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
}