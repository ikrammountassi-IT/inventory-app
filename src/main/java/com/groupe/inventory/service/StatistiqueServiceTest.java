package com.groupe.inventory.service;

import static org.junit.jupiter.api.Assertions.*;

import com.groupe.inventory.model.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class StatistiqueServiceTest {

    private final List<Produit> produits = List.of(
            new ProduitElectronique("Souris", 100, 2, 1, null, 12),
            new ProduitAlimentaire("Lait", 10, 0, 5, null,
                    LocalDate.now().plusDays(3)));

    @Test
    void valeurTotale_additionnePrixFoisQuantite() {
        assertEquals(
                200.0,
                StatistiqueService.valeurTotale(produits),
                0.001);
    }

    @Test
    void valeurParCategorie_regroupeCorrectement() {
        Map<Categorie, Double> m =
                StatistiqueService.valeurParCategorie(produits);

        assertEquals(200.0, m.get(Categorie.ELECTRONIQUE), 0.001);
        assertEquals(0.0, m.get(Categorie.ALIMENTAIRE), 0.001);
    }

    @Test
    void enRupture_retourneLesProduitsAQuantiteZero() {
        List<Produit> r = StatistiqueService.enRupture(produits);

        assertEquals(1, r.size());
        assertEquals("Lait", r.get(0).getNom());
    }

    @Test
    void top5_additionneLesSortiesSeulement() {
        Produit a = new ProduitElectronique("A", 10, 50, 1, null, 12);

        List<MouvementStock> mv = List.of(
                new MouvementStock(a, TypeMouvement.SORTIE, 3),
                new MouvementStock(a, TypeMouvement.SORTIE, 2),
                new MouvementStock(a, TypeMouvement.ENTREE, 10));

        assertEquals(5, StatistiqueService.top5(mv).get("A").intValue());
    }

    @Test
    void bonCommande_totalEstLaSommeDesLignes() {
        BonCommande bon = new BonCommande(
                new Fournisseur("Tech", "", ""));

        bon.ajouterLigne(
                new LigneCommande(produits.get(0), 2, 50.0));

        bon.ajouterLigne(
                new LigneCommande(produits.get(1), 10, 5.0));

        assertEquals(150.0, bon.total(), 0.001);
        assertEquals(StatutCommande.EN_ATTENTE, bon.getStatut());
    }
}