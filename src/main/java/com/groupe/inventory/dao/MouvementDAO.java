package com.groupe.inventory.dao;
import java.util.List;

import com.groupe.inventory.model.MouvementStock;
import com.groupe.inventory.util.JPAUtil;

import jakarta.persistence.EntityManager;
public class MouvementDAO {
    public MouvementStock save(MouvementStock m) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(m);
            em.getTransaction().commit();
            return m;
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }
    public List<MouvementStock> findAll() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery(
                    "SELECT m FROM MouvementStock m ORDER BY m.dateMouvement DESC, m.id DESC",
                    MouvementStock.class).getResultList();
        } finally {
            em.close();
                    }
    }
}