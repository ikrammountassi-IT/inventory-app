package com.groupe.inventory.view;

import com.groupe.inventory.controller.CommandeController;
import com.groupe.inventory.exception.DonneeInvalideException;
import com.groupe.inventory.model.BonCommande;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class BonCommandePanel extends JPanel {

    private final CommandeController controller = new CommandeController();
    private List<BonCommande> affiches = new ArrayList<>();

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"N°", "Fournisseur", "Date", "Statut", "Lignes", "Total (DH)"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };

    private final JTable table = new JTable(model);

    public BonCommandePanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JButton nouveau = new JButton("Nouveau bon");
        JButton recevoir = new JButton("Réceptionner");
        JButton annuler = new JButton("Annuler le bon");
        JButton actualiser = new JButton("Actualiser");

        nouveau.addActionListener(e -> nouveau());
        recevoir.addActionListener(e -> recevoir());
        annuler.addActionListener(e -> annuler());
        actualiser.addActionListener(e -> charger());

        JPanel bas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bas.add(nouveau);
        bas.add(recevoir);
        bas.add(annuler);
        bas.add(actualiser);

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bas, BorderLayout.SOUTH);

        charger();
    }

    public void charger() {
        affiches = controller.lister();
        model.setRowCount(0);

        for (BonCommande b : affiches) {
            model.addRow(new Object[]{
                    b.getId(),
                    b.getFournisseur().getNom(),
                    b.getDateCommande(),
                    b.getStatut(),
                    b.getLignes().size(),
                    String.format("%.2f", b.total())
            });
        }
    }

    private BonCommande selection() {
        int row = table.getSelectedRow();

        if (row < 0) {
            JOptionPane.showMessageDialog(
                    this, "Sélectionnez d'abord un bon.", "Information",
                    JOptionPane.INFORMATION_MESSAGE);
            return null;
        }

        return affiches.get(row);
    }

    private void nouveau() {
        BonCommandeDialog d = new BonCommandeDialog(
                SwingUtilities.getWindowAncestor(this), controller);

        d.setVisible(true);

        if (d.isCree())
            charger();
    }

    private void recevoir() {
        BonCommande b = selection();

        if (b == null) return;

        executer(
                () -> controller.recevoir(b.getId()),
                "Bon réceptionné : le stock a été mis à jour.");
    }

    private void annuler() {
        BonCommande b = selection();

        if (b == null) return;

        executer(
                () -> controller.annuler(b.getId()),
                "Bon annulé.");
    }

    private void executer(Runnable action, String messageSucces) {
        try {
            action.run();
            charger();

            JOptionPane.showMessageDialog(
                    this, messageSucces, "Information",
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (DonneeInvalideException ex) {
            JOptionPane.showMessageDialog(
                    this, ex.getMessage(), "Opération refusée",
                    JOptionPane.WARNING_MESSAGE);

        } catch (RuntimeException ex) {
            JOptionPane.showMessageDialog(
                    this, "Erreur : " + ex.getMessage(), "Erreur",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}