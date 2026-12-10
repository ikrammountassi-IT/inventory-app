package com.groupe.inventory.service;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.groupe.inventory.dao.ProduitDAO;
import com.groupe.inventory.exception.DonneeInvalideException;
import com.groupe.inventory.exception.ProduitIntrouvableException;
import com.groupe.inventory.model.Categorie;
import com.groupe.inventory.model.Produit;

public class ProduitService {
    private final ProduitDAO dao = new ProduitDAO();

    // ---- À utiliser par les autres membres ----
    public List<Produit> findAll() {
        return dao.findAll();
    }

    public Produit findById(Long id) {
        return dao.findById(id).orElseThrow(() -> new ProduitIntrouvableException(id));
    }

    // ---- CRUD avec validation ----
    public Produit ajouter(Produit p) {
        valider(p);
        return dao.save(p);
    }

    public Produit modifier(Produit p) {
        valider(p);
        findById(p.getId()); // lève ProduitIntrouvableException si absent
        return dao.update(p);
    }

    public void supprimer(Long id) {
        findById(id);
        dao.delete(id);
    }

    public static void valider(Produit p) {
        if (p.getNom() == null || p.getNom().isBlank())
            throw new DonneeInvalideException("Le nom du produit est obligatoire.");
        if (p.getPrix() < 0)
            throw new DonneeInvalideException("Le prix ne peut pas être négatif.");
        if (p.getQuantite() < 0)
            throw new DonneeInvalideException("La quantité ne peut pas être négative.");
        if (p.getSeuilMin() < 0)
            throw new DonneeInvalideException("Le seuil minimum ne peut pas être négatif.");
        if (p.getFournisseur() == null)
            throw new DonneeInvalideException("Le fournisseur est obligatoire.");
    }

    // ---- Recherche, filtres, tri (Streams) ----
    public List<Produit> rechercher(String texte, Categorie categorie) {
        String t = texte == null ? "" : texte.trim().toLowerCase();
        return findAll().stream()
                .filter(p -> p.getNom().toLowerCase().contains(t))
                .filter(p -> categorie == null || p.getCategorie() == categorie)
                .collect(Collectors.toList());
    }

    public List<Produit> trierParPrix() {
        return findAll().stream()
                .sorted(Comparator.comparingDouble(Produit::getPrix))
                .collect(Collectors.toList());
    }

    public List<Produit> produitsSousSeuil() {
        return findAll().stream()
                .filter(Produit::estSousSeuil)
                .collect(Collectors.toList());
    }

    public double valeurTotaleStock() {
        return findAll().stream().mapToDouble(Produit::valeurStock).sum();
    }

    public Map<Categorie, Double> valeurParCategorie() {
        return findAll().stream().collect(
                Collectors.groupingBy(Produit::getCategorie,
                        Collectors.summingDouble(Produit::valeurStock)));
    }
}