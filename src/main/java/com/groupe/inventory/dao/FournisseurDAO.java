package com.groupe.inventory.dao;

import java.util.List;
import java.util.Optional;

import com.groupe.inventory.model.Fournisseur;
import com.groupe.inventory.util.JPAUtil;

import jakarta.persistence.EntityManager;

public class FournisseurDAO {

    public Fournisseur save(Fournisseur f) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(f);
            em.getTransaction().commit();
            return f;
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public Fournisseur update(Fournisseur f) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Fournisseur merged = em.merge(f);
            em.getTransaction().commit();
            return merged;
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public void delete(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            em.getTransaction().begin();
            Fournisseur f = em.find(Fournisseur.class, id);
            if (f != null) em.remove(f);
            em.getTransaction().commit();
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public Optional<Fournisseur> findById(Long id) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return Optional.ofNullable(em.find(Fournisseur.class, id));
        } finally {
            em.close();
        }
    }

    public List<Fournisseur> findAll() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            return em.createQuery("SELECT f FROM Fournisseur f ORDER BY f.nom", Fournisseur.class)
                     .getResultList();
        } finally {
            em.close();
        }
    }
}