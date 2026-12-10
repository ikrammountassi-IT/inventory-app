package com.groupe.inventory.service;

import java.util.List;

import com.groupe.inventory.dao.FournisseurDAO;
import com.groupe.inventory.dao.ProduitDAO;
import com.groupe.inventory.exception.DonneeInvalideException;
import com.groupe.inventory.model.Fournisseur;

public class FournisseurService {
    private final FournisseurDAO dao = new FournisseurDAO();
    private final ProduitDAO produitDAO = new ProduitDAO();

    public List<Fournisseur> findAll() {
        return dao.findAll();
    }

    public Fournisseur findById(Long id) {
        return dao.findById(id)
                .orElseThrow(() -> new DonneeInvalideException("Fournisseur introuvable (id = " + id + ")"));
    }

    public Fournisseur ajouter(Fournisseur f) {
        valider(f);
        return dao.save(f);
    }

    public Fournisseur modifier(Fournisseur f) {
        valider(f);
        findById(f.getId());
        return dao.update(f);
    }

    public void supprimer(Long id) {
        findById(id);
        boolean utilise = produitDAO.findAll().stream()
                .anyMatch(p -> p.getFournisseur() != null && id.equals(p.getFournisseur().getId()));
        if (utilise)
            throw new DonneeInvalideException("Impossible de supprimer : des produits utilisent ce fournisseur.");
        dao.delete(id);
    }

    public static void valider(Fournisseur f) {
        if (f.getNom() == null || f.getNom().isBlank())
            throw new DonneeInvalideException("Le nom du fournisseur est obligatoire.");
        String email = f.getEmail();
        if (email != null && !email.isBlank() && !email.contains("@"))
            throw new DonneeInvalideException("L'adresse email n'est pas valide.");
    }
}