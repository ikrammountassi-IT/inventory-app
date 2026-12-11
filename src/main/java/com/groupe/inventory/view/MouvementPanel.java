package com.groupe.inventory.view;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.format.DateTimeFormatter;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;

import com.groupe.inventory.controller.StockController;
import com.groupe.inventory.exception.DonneeInvalideException;
import com.groupe.inventory.exception.StockInsuffisantException;
import com.groupe.inventory.model.MouvementStock;
import com.groupe.inventory.model.Produit;
import com.groupe.inventory.model.TypeMouvement;
public class MouvementPanel extends JPanel {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private final StockController controller = new StockController();
    private final JComboBox<Produit> produits = new JComboBox<>();
    private final JSpinner quantite = new JSpinner(new SpinnerNumberModel(1, 1, 100000, 1));
    private final DefaultTableModel model = new DefaultTableModel(
                    new String[]{"Date", "Produit", "Type", "Quantité"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    public MouvementPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JButton entree = new JButton("Entrée (réception)");
        JButton sortie = new JButton("Sortie (vente)");
        entree.addActionListener(e -> enregistrer(TypeMouvement.ENTREE));
        sortie.addActionListener(e -> enregistrer(TypeMouvement.SORTIE));
        JPanel haut = new JPanel(new FlowLayout(FlowLayout.LEFT));
        haut.add(new JLabel("Produit :"));
        haut.add(produits);
        haut.add(new JLabel("Quantité :"));
        haut.add(quantite);
        haut.add(entree);
        haut.add(sortie);
        JTable table = new JTable(model);
        table.setRowHeight(24);
        add(haut, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        charger();
    }
    public void charger() {
        Produit choisi = (Produit) produits.getSelectedItem();
        try {
            produits.removeAllItems();
            for (Produit p : controller.produits()) {
                produits.addItem(p);
                if (choisi != null && p.getId().equals(choisi.getId())) produits.setSelectedItem(p);
            }
            model.setRowCount(0);
            for (MouvementStock m : controller.historique()) {
                model.addRow(new Object[]{m.getDateMouvement().format(FORMAT),
                        m.getProduit().getNom(), m.getTypeMouvement(), m.getQuantite()});
            }
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Erreur de chargement : " + ex.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
    private void enregistrer(TypeMouvement type) {
        try {
            controller.enregistrer((Produit) produits.getSelectedItem(), type, (Integer) quantite.getValue());
            charger();
        } catch (StockInsuffisantException | DonneeInvalideException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Opération refusée",
                    JOptionPane.WARNING_MESSAGE);
        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(this, "Erreur : " + ex.getMessage(), "Erreur",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}