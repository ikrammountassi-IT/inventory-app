package com.groupe.inventory.util;

import com.groupe.inventory.model.Fournisseur;
import com.groupe.inventory.model.Produit;
import com.groupe.inventory.service.FournisseurService;
import com.groupe.inventory.service.ProduitService;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class SauvegardeService {

    private final ProduitService produitService = new ProduitService();

    private final FournisseurService fournisseurService =
            new FournisseurService();

    public void sauvegarder(Path fichier) throws IOException {

        List<ProduitSauvegarde> liste = new ArrayList<>();

        for (Produit p : produitService.findAll())
            liste.add(ProduitSauvegarde.de(p));

        try (ObjectOutputStream out =
                new ObjectOutputStream(Files.newOutputStream(fichier))) {

            out.writeObject(liste);
        }
    }

    /** Recrée les produits absents de la base. Retourne le nombre de produits ajoutés. */
    @SuppressWarnings("unchecked")
    public int restaurer(Path fichier)
            throws IOException, ClassNotFoundException {

        List<ProduitSauvegarde> liste;

        try (ObjectInputStream in =
                new ObjectInputStream(Files.newInputStream(fichier))) {

            liste = (List<ProduitSauvegarde>) in.readObject();
        }

        Set<String> existants = produitService.findAll().stream()
                .map(p -> p.getNom().toLowerCase())
                .collect(Collectors.toSet());

        List<Fournisseur> fournisseurs =
                new ArrayList<>(fournisseurService.findAll());

        int ajoutes = 0;

        for (ProduitSauvegarde s : liste) {

            if (existants.contains(s.nom().toLowerCase()))
                continue;

            Fournisseur f = fournisseurs.stream()
                    .filter(x -> x.getNom().equalsIgnoreCase(s.fournisseur()))
                    .findFirst()
                    .orElseGet(() -> {

                        Fournisseur nouveau = fournisseurService.ajouter(
                            new Fournisseur(s.fournisseur(), "", "")
                        );

                        fournisseurs.add(nouveau);

                        return nouveau;
                    });

            produitService.ajouter(s.versProduit(f));

            ajoutes++;
        }

        return ajoutes;
    }
}