package com.groupe.inventory.controller;

import java.util.List;

import com.groupe.inventory.model.Fournisseur;
import com.groupe.inventory.service.FournisseurService;

public class FournisseurController {
    private final FournisseurService service = new FournisseurService();

    public List<Fournisseur> lister() {
        return service.findAll();
    }

    public void enregistrer(Long id, String nom, String telephone, String email) {
        if (id == null) {
            service.ajouter(new Fournisseur(nom.trim(), telephone.trim(), email.trim()));
        } else {
            Fournisseur f = service.findById(id);
            f.setNom(nom.trim());
            f.setTelephone(telephone.trim());
            f.setEmail(email.trim());
            service.modifier(f);
        }
    }

    public void supprimer(Long id) {
        service.supprimer(id);
    }
}