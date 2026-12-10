package com.groupe.inventory.controller;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

import com.groupe.inventory.exception.DonneeInvalideException;
import com.groupe.inventory.model.Categorie;
import com.groupe.inventory.model.Fournisseur;
import com.groupe.inventory.model.Produit;
import com.groupe.inventory.model.ProduitAlimentaire;
import com.groupe.inventory.model.ProduitElectronique;
import com.groupe.inventory.service.FournisseurService;
import com.groupe.inventory.service.ProduitService;

public class ProduitController {
    private final ProduitService service = new ProduitService();
    private final FournisseurService fournisseurService = new FournisseurService();

    public List<Produit> lister(String recherche, Categorie categorie) {
        return service.rechercher(recherche, categorie);
    }

    public List<Fournisseur> fournisseurs() {
        return fournisseurService.findAll();
    }

    public void supprimer(Long id) {
        service.supprimer(id);
    }

    public void enregistrer(ProduitForm f) {
        String nom = f.nom() == null ? "" : f.nom().trim();
        double prix = lireDouble(f.prix(), "Prix");
        int quantite = lireEntier(f.quantite(), "Quantité");
        int seuil = lireEntier(f.seuilMin(), "Seuil minimum");

        if (f.id() == null) {
            service.ajouter(creer(f, nom, prix, quantite, seuil));
        } else {
            Produit p = service.findById(f.id());
            p.setNom(nom);
            p.setPrix(prix);
            p.setQuantite(quantite);
            p.setSeuilMin(seuil);
            p.setFournisseur(f.fournisseur());
            appliquerExtra(p, f.extra());
            service.modifier(p);
        }
    }

    private Produit creer(ProduitForm f, String nom, double prix, int qte, int seuil) {
        if (f.type() == Categorie.ALIMENTAIRE) {
            return new ProduitAlimentaire(nom, prix, qte, seuil, f.fournisseur(), lireDate(f.extra()));
        } else if (f.type() == Categorie.ELECTRONIQUE) {
            return new ProduitElectronique(nom, prix, qte, seuil, f.fournisseur(),
                    lireEntier(f.extra(), "Garantie"));
        }
        throw new DonneeInvalideException("Type de produit non géré.");
    }

    private void appliquerExtra(Produit p, String extra) {
        if (p instanceof ProduitAlimentaire a) {
            a.setDatePeremption(lireDate(extra));
        } else if (p instanceof ProduitElectronique e) {
            e.setGarantieMois(lireEntier(extra, "Garantie"));
        }
    }

    private double lireDouble(String texte, String champ) {
        try {
            return Double.parseDouble(texte.trim().replace(',', '.'));
        } catch (NumberFormatException | NullPointerException e) {
            throw new DonneeInvalideException(champ + " : saisissez un nombre valide.");
        }
    }

    private int lireEntier(String texte, String champ) {
        try {
            return Integer.parseInt(texte.trim());
        } catch (NumberFormatException | NullPointerException e) {
            throw new DonneeInvalideException(champ + " : saisissez un nombre entier valide.");
        }
    }

    private LocalDate lireDate(String texte) {
        try {
            return LocalDate.parse(texte.trim());
        } catch (DateTimeParseException | NullPointerException e) {
            throw new DonneeInvalideException("Date de péremption invalide (format aaaa-mm-jj).");
        }
    }
}