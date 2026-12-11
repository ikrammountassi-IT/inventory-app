package com.groupe.inventory.service;
import com.groupe.inventory.dao.MouvementDAO;
import com.groupe.inventory.exception.DonneeInvalideException;
import com.groupe.inventory.exception.ProduitIntrouvableException;
import com.groupe.inventory.exception.StockInsuffisantException;
import com.groupe.inventory.model.MouvementStock;
import com.groupe.inventory.model.Produit;
import com.groupe.inventory.model.TypeMouvement;
import com.groupe.inventory.util.JPAUtil;
import jakarta.persistence.EntityManager;
import java.util.List;
public class StockService {
    private final MouvementDAO mouvementDAO = new MouvementDAO();
    private final ProduitService produitService = new ProduitService();
    public void entree(Produit produit, int quantite) {
        enregistrer(produit, quantite, TypeMouvement.ENTREE);
    }
    public void sortie(Produit produit, int quantite) {
        enregistrer(produit, quantite, TypeMouvement.SORTIE);
    }
    // Une seule transaction : si l'enregistrement du mouvement échoue,
    // la quantité du produit n'est PAS modifiée (rollback).
    private void enregistrer(Produit produit, int quantite, TypeMouvement type) {
        if (quantite <= 0)
            throw new DonneeInvalideException("La quantité doit être strictement positive.");
        if (produit == null || produit.getId() == null)
            throw new DonneeInvalideException("Produit invalide.");
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Produit p = em.find(Produit.class, produit.getId());
            if (p == null) throw new ProduitIntrouvableException(produit.getId());
            if (type == TypeMouvement.SORTIE && p.getQuantite() < quantite)
                throw new StockInsuffisantException(p.getNom(), p.getQuantite(), quantite);
            p.setQuantite(type == TypeMouvement.ENTREE
                    ? p.getQuantite() + quantite
                    : p.getQuantite() - quantite);
            em.persist(new MouvementStock(p, type, quantite));
            em.getTransaction().commit();
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }
    public List<MouvementStock> historique() {
        return mouvementDAO.findAll();
    }
    public List<Produit> produitsSousSeuil() {
        return produitService.produitsSousSeuil();
    }
}