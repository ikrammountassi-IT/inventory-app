package com.groupe.inventory.exception;
public class StockInsuffisantException extends RuntimeException {
    public StockInsuffisantException(String produit, int disponible, int demande) {
        super("Stock insuffisant pour « " + produit + " » : disponible = "
                + disponible + ", demandé = " + demande);
    }
}