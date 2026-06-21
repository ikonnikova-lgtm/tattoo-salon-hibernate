package com.tattoo.repository;

import com.tattoo.entity.Session;
import com.tattoo.util.HibernateUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

public class SessionRepository extends GenericRepository<Session, Integer> {

    public SessionRepository() {
        super(Session.class);
    }

    public List<Session> findByClientId(Integer clientId) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                            "FROM Session s JOIN FETCH s.client JOIN FETCH s.master " +
                                    "WHERE s.client.id = :clientId ORDER BY s.startTimestamp DESC",
                            Session.class)
                    .setParameter("clientId", clientId)
                    .getResultList();
        }
    }

    public List<Session> findByMasterId(Integer masterId) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                            "FROM Session s JOIN FETCH s.client JOIN FETCH s.master " +
                                    "WHERE s.master.id = :masterId ORDER BY s.startTimestamp DESC",
                            Session.class)
                    .setParameter("masterId", masterId)
                    .getResultList();
        }
    }

    public List<Session> findByDateBetween(OffsetDateTime from, OffsetDateTime to) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                            "FROM Session s JOIN FETCH s.client JOIN FETCH s.master " +
                                    "WHERE s.startTimestamp BETWEEN :from AND :to ORDER BY s.startTimestamp",
                            Session.class)
                    .setParameter("from", from)
                    .setParameter("to", to)
                    .getResultList();
        }
    }

    public List<Session> findSessionsWithMaterials() {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                            "SELECT DISTINCT s FROM Session s " +
                                    "LEFT JOIN FETCH s.client " +
                                    "LEFT JOIN FETCH s.master " +
                                    "LEFT JOIN FETCH s.materials m " +
                                    "LEFT JOIN FETCH m.material " +
                                    "ORDER BY s.id",
                            Session.class)
                    .getResultList();
        }
    }

    public List<Session> findSessionsByCostGreaterThan(BigDecimal minCost) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                            "FROM Session s JOIN FETCH s.client JOIN FETCH s.master " +
                                    "WHERE s.totalCost > :minCost ORDER BY s.totalCost DESC",
                            Session.class)
                    .setParameter("minCost", minCost)
                    .getResultList();
        }
    }

    public BigDecimal getAverageCost() {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                            "SELECT AVG(s.totalCost) FROM Session s",
                            BigDecimal.class)
                    .getSingleResult();
        }
    }

    public void updateCost(int sessionId, BigDecimal newCost) {
        EntityManager em = HibernateUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Session session = em.find(Session.class, sessionId);
            if (session != null) {
                session.setTotalCost(newCost);
            }
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }
}