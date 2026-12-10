package com.groupe.inventory.view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import com.groupe.inventory.controller.FournisseurController;
import com.groupe.inventory.exception.DonneeInvalideException;
import com.groupe.inventory.model.Fournisseur;

public class FournisseurPanel extends JPanel {
    private final FournisseurController controller = new FournisseurController();
    private List<Fournisseur> affiches = new ArrayList<>();

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Nom", "Téléphone", "Email"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);

    public FournisseurPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JButton ajouter = new JButton("Ajouter");
        JButton modifier = new JButton("Modifier");
        JButton supprimer = new JButton("Supprimer");
        JButton actualiser = new JButton("Actualiser");
        ajouter.addActionListener(e -> saisir(null));
        modifier.addActionListener(e -> {
            Fournisseur f = selection();
            if (f != null) saisir(f);
        });
        supprimer.addActionListener(e -> supprimer());
        actualiser.addActionListener(e -> charger());

        JPanel bas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bas.add(ajouter);
        bas.add(modifier);
        bas.add(supprimer);
        bas.add(actualiser);

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bas, BorderLayout.SOUTH);
        charger();
    }

    public void charger() {
        affiches = controller.lister();
        model.setRowCount(0);
        for (Fournisseur f : affiches) {
            model.addRow(new Object[]{f.getId(), f.getNom(), f.getTelephone(), f.getEmail()});
        }
    }

    private Fournisseur selection() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Sélectionnez d'abord un fournisseur.",
                    "Information", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        return affiches.get(row);
    }

    private static String vide(String s) {
        return s == null ? "" : s;
    }

    private void saisir(Fournisseur existant) {
        JTextField nom = new JTextField(existant == null ? "" : vide(existant.getNom()), 20);
        JTextField tel = new JTextField(existant == null ? "" : vide(existant.getTelephone()));
        JTextField email = new JTextField(existant == null ? "" : vide(existant.getEmail()));
        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        form.add(new JLabel("Nom *"));       form.add(nom);
        form.add(new JLabel("Téléphone"));   form.add(tel);
        form.add(new JLabel("Email"));       form.add(email);
        String titre = existant == null ? "Nouveau fournisseur" : "Modifier le fournisseur";

        while (true) {
            int r = JOptionPane.showConfirmDialog(this, form, titre,
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (r != JOptionPane.OK_OPTION) return;
            try {
                controller.enregistrer(existant == null ? null : existant.getId(),
                        nom.getText(), tel.getText(), email.getText());
                charger();
                return;
            } catch (DonneeInvalideException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Saisie invalide",
                        JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void supprimer() {
        Fournisseur f = selection();
        if (f == null) return;
        int r = JOptionPane.showConfirmDialog(this,
                "Supprimer le fournisseur « " + f.getNom() + " » ?", "Confirmation",
                JOptionPane.YES_NO_OPTION);
        if (r != JOptionPane.YES_OPTION) return;
        try {
            controller.supprimer(f.getId());
            charger();
        } catch (DonneeInvalideException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Suppression impossible",
                    JOptionPane.WARNING_MESSAGE);
        }
    }
}