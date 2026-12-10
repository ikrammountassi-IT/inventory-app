package com.groupe.inventory.model;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class ProduitTest {

    @Test
    void valeurStock_estPrixFoisQuantite() {
        Produit p = new ProduitElectronique("Souris", 100.0, 5, 2, null, 12);
        assertEquals(500.0, p.valeurStock(), 0.001);
    }

    @Test
    void estSousSeuil_quandQuantiteEgaleOuInferieureAuSeuil() {
        assertTrue(new ProduitElectronique("A", 10, 2, 2, null, 12).estSousSeuil());
        assertFalse(new ProduitElectronique("B", 10, 3, 2, null, 12).estSousSeuil());
    }

    @Test
    void polymorphisme_getDetailsDifferentSelonLeType() {
        Produit a = new ProduitAlimentaire("Lait", 7, 10, 2, null, LocalDate.of(2030, 1, 1));
        Produit e = new ProduitElectronique("Clavier", 200, 4, 1, null, 24);
        assertTrue(a.getDetails().contains("2030"));
        assertTrue(e.getDetails().contains("24"));
    }

    @Test
    void produitAlimentaire_perime() {
        ProduitAlimentaire p = new ProduitAlimentaire("Yaourt", 3, 10, 2, null, LocalDate.now().minusDays(1));
        assertTrue(p.estPerime());
    }
}