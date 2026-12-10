package com.groupe.inventory.view;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import com.groupe.inventory.controller.StockController;
import com.groupe.inventory.model.Produit;
public class AlertePanel extends JPanel {
    private final StockController controller = new StockController();
    private final JLabel resume = new JLabel();
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Produit", "Catégorie", "Quantité", "Seuil min", "Fournisseur"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    public AlertePanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JButton actualiser = new JButton("Actualiser");
        actualiser.addActionListener(e -> charger());
                JPanel haut = new JPanel(new FlowLayout(FlowLayout.LEFT));
        haut.add(resume);
        haut.add(actualiser);
        JTable table = new JTable(model);
        table.setRowHeight(24);
        add(haut, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        charger();
    }
    public void charger() {
        List<Produit> liste = controller.alertes();
        model.setRowCount(0);
        for (Produit p : liste) {
            model.addRow(new Object[]{p.getNom(), p.getCategorie(), p.getQuantite(), p.getSeuilMin(),
                    p.getFournisseur() == null ? "" : p.getFournisseur().getNom()});
        }
        if (liste.isEmpty()) {
            resume.setForeground(new Color(0, 120, 0));
            resume.setText("Aucune alerte : tous les stocks sont suffisants.   ");
        } else {
            resume.setForeground(Color.RED);
            resume.setText(liste.size() + " produit(s) sous le seuil minimum !   ");
        }
    }
}