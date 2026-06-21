package com.tattoo.repository;

import com.tattoo.entity.SessionMaterial;
import com.tattoo.util.HibernateUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.util.List;

public class SessionMaterialRepository extends GenericRepository<SessionMaterial, Integer> {

    public SessionMaterialRepository() {
        super(SessionMaterial.class);
    }

    public List<SessionMaterial> findBySessionId(Integer sessionId) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                            "FROM SessionMaterial sm JOIN FETCH sm.material WHERE sm.session.id = :sessionId",
                            SessionMaterial.class)
                    .setParameter("sessionId", sessionId)
                    .getResultList();
        }
    }

    public List<SessionMaterial> findByMaterialId(Integer materialId) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                            "FROM SessionMaterial sm JOIN FETCH sm.session WHERE sm.material.id = :materialId",
                            SessionMaterial.class)
                    .setParameter("materialId", materialId)
                    .getResultList();
        }
    }

    public List<Object[]> getTotalMaterialUsage() {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                            "SELECT m.name, SUM(sm.count) FROM SessionMaterial sm " +
                                    "JOIN sm.material m GROUP BY m.name ORDER BY SUM(sm.count) DESC",
                            Object[].class)
                    .getResultList();
        }
    }

    public List<Object[]> getMaterialUsageBySession() {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                            "SELECT s.id, m.name, sm.count FROM SessionMaterial sm " +
                                    "JOIN sm.session s JOIN sm.material m ORDER BY s.id, m.name",
                            Object[].class)
                    .getResultList();
        }
    }

    public void deleteBySessionId(Integer sessionId) {
        EntityManager em = HibernateUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.createQuery("DELETE FROM SessionMaterial sm WHERE sm.session.id = :sessionId")
                    .setParameter("sessionId", sessionId)
                    .executeUpdate();
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }
}