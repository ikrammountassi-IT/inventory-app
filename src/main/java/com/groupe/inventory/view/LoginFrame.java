package com.groupe.inventory.view;
import com.groupe.inventory.controller.AuthController;
import com.groupe.inventory.exception.AuthentificationException;
import com.groupe.inventory.model.Utilisateur;
import java.awt.*;
import javax.swing.*;
public class LoginFrame extends JFrame {
    private final AuthController controller = new AuthController();
    private final JTextField login = new JTextField(15);
    private final JPasswordField motDePasse = new JPasswordField(15);
    public LoginFrame() {
        super("Connexion - Gestion de stock");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(16, 16, 8, 16));
        form.add(new JLabel("Login"));
        form.add(login);
        form.add(new JLabel("Mot de passe"));
        form.add(motDePasse);
        JButton ok = new JButton("Se connecter");
        ok.addActionListener(e -> connecter());
        getRootPane().setDefaultButton(ok);
        JPanel bas = new JPanel(new FlowLayout(FlowLayout.CENTER));
        bas.add(ok);
        JLabel aide = new JLabel("Comptes de démo : admin / admin123 ou magasinier / magasin123",
                SwingConstants.CENTER);
        aide.setFont(aide.getFont().deriveFont(10f));
        add(form, BorderLayout.NORTH);
        add(bas, BorderLayout.CENTER);
        add(aide, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(null);
    }
    private void connecter() {
        try {
            Utilisateur u = controller.connecter(login.getText(), motDePasse.getPassword());
            dispose();
            new MainFrame(u).setVisible(true);
        } catch (AuthentificationException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Connexion refusée",
                    JOptionPane.WARNING_MESSAGE);
            motDePasse.setText("");
        }
    }
}