package com.groupe.inventory.dao;

import com.groupe.inventory.model.BonCommande;
import com.groupe.inventory.util.JPAUtil;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Optional;

public class BonCommandeDAO {

    public BonCommande save(BonCommande b) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(b);
            em.getTransaction().commit();
            return b;
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive())
                em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public BonCommande update(BonCommande b) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            BonCommande merged = em.merge(b);
            em.getTransaction().commit();
            return merged;
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive())
                em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public Optional<BonCommande> findById(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return Optional.ofNullable(
                em.find(BonCommande.class, id)
            );
        } finally {
            em.close();
        }
    }

    public List<BonCommande> findAll() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                "SELECT DISTINCT b FROM BonCommande b ORDER BY b.dateCommande DESC, b.id DESC",
                BonCommande.class
            ).getResultList();
        } finally {
            em.close();
        }
    }
}