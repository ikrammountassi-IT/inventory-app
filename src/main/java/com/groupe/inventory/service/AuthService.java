package com.groupe.inventory.service;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

import com.groupe.inventory.dao.UtilisateurDAO;
import com.groupe.inventory.exception.AuthentificationException;
import com.groupe.inventory.model.Role;
import com.groupe.inventory.model.Utilisateur;
public class AuthService {
    private final UtilisateurDAO dao = new UtilisateurDAO();
    public static String hasher(String motDePasse) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(motDePasse.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
    public Utilisateur login(String login, String motDePasse) {
                if (login == null || login.isBlank() || motDePasse == null || motDePasse.isEmpty())
            throw new AuthentificationException("Login et mot de passe obligatoires.");
        Utilisateur u = dao.findByLogin(login.trim())
                .orElseThrow(() -> new AuthentificationException("Login ou mot de passe incorrect."));
        if (!u.getMotDePasseHash().equals(hasher(motDePasse)))
            throw new AuthentificationException("Login ou mot de passe incorrect.");
        return u;
    }
    public void creerComptesParDefaut() {
        if (dao.count() > 0) return;
        dao.save(new Utilisateur("admin", hasher("admin123"), Role.ADMIN));
        dao.save(new Utilisateur("magasinier", hasher("magasin123"), Role.MAGASINIER));
    }
}
