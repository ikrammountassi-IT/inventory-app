package com.groupe.inventory.service;

import static org.junit.jupiter.api.Assertions.*;

import com.groupe.inventory.exception.DonneeInvalideException;
import com.groupe.inventory.model.*;
import org.junit.jupiter.api.Test;

class ProduitServiceTest {
    private final Fournisseur f = new Fournisseur("Atlas", "0600000000", "a@atlas.ma");

    @Test
    void prixNegatif_estRefuse() {
        Produit p = new ProduitElectronique("Souris", -1, 5, 2, f, 12);
        assertThrows(DonneeInvalideException.class, () -> ProduitService.valider(p));
    }

    @Test
    void nomVide_estRefuse() {
        Produit p = new ProduitElectronique("  ", 10, 5, 2, f, 12);
        assertThrows(DonneeInvalideException.class, () -> ProduitService.valider(p));
    }

    @Test
    void fournisseurObligatoire() {
        Produit p = new ProduitElectronique("Souris", 10, 5, 2, null, 12);
        assertThrows(DonneeInvalideException.class, () -> ProduitService.valider(p));
    }

    @Test
    void produitValide_estAccepte() {
        Produit p = new ProduitElectronique("Souris", 10, 5, 2, f, 12);
        assertDoesNotThrow(() -> ProduitService.valider(p));
    }
}