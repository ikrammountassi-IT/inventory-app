package com.groupe.inventory.dao;
import java.util.Optional;

import com.groupe.inventory.model.Utilisateur;
import com.groupe.inventory.util.JPAUtil;

import jakarta.persistence.EntityManager;
public class UtilisateurDAO {
    public Utilisateur save(Utilisateur u) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(u);
            em.getTransaction().commit();
            return u;
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }
    public Optional<Utilisateur> findByLogin(String login) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT u FROM Utilisateur u WHERE u.login = :l", Utilisateur.class)
                     .setParameter("l", login)
                     .getResultStream().findFirst();
        } finally {
            em.close();
        }
    }
    public long count() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT COUNT(u) FROM Utilisateur u", Long.class).getSingleResult();
        } finally {
            em.close();
        }
    }
}