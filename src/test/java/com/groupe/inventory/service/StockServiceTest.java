package com.groupe.inventory.service;
import static org.junit.jupiter.api.Assertions.*;
import com.groupe.inventory.exception.DonneeInvalideException;
import com.groupe.inventory.exception.StockInsuffisantException;
import com.groupe.inventory.model.ProduitElectronique;
import org.junit.jupiter.api.Test;
class StockServiceTest {
    @Test
    void quantiteNulle_estRefusee() {
        ProduitElectronique p = new ProduitElectronique("Souris", 10, 5, 2, null, 12);
        assertThrows(DonneeInvalideException.class, () -> new StockService().entree(p, 0));
    }
    @Test
    void quantiteNegative_estRefusee() {
        ProduitElectronique p = new ProduitElectronique("Souris", 10, 5, 2, null, 12);
        assertThrows(DonneeInvalideException.class, () -> new StockService().sortie(p, -3));
    }
    @Test
    void produitAbsent_estRefuse() {
        assertThrows(DonneeInvalideException.class, () -> new StockService().entree(null, 1));
    }
    @Test
    void messageStockInsuffisant_contientLesInfos() {
        StockInsuffisantException e = new StockInsuffisantException("Souris", 2, 5);
        assertTrue(e.getMessage().contains("Souris"));
        assertTrue(e.getMessage().contains("5"));
    }
}