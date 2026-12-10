package com.groupe.inventory.controller;
import com.groupe.inventory.model.Utilisateur;
import com.groupe.inventory.service.AuthService;
public class AuthController {
    private final AuthService service = new AuthService();
    public Utilisateur connecter(String login, char[] motDePasse) {
        return service.login(login, new String(motDePasse));
    }
}