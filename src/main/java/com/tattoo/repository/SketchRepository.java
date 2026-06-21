package com.tattoo.repository;

import com.tattoo.entity.Sketch;
import com.tattoo.util.HibernateUtil;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public class SketchRepository extends GenericRepository<Sketch, Integer> {

    public SketchRepository() {
        super(Sketch.class);
    }

    public List<Sketch> findByComplexity(String complexity) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                            "FROM Sketch s WHERE s.complexity = :complexity ORDER BY s.id",
                            Sketch.class)
                    .setParameter("complexity", complexity)
                    .getResultList();
        }
    }

    public List<Sketch> findByCostBetween(BigDecimal min, BigDecimal max) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                            "FROM Sketch s WHERE s.approximateCost BETWEEN :min AND :max ORDER BY s.approximateCost",
                            Sketch.class)
                    .setParameter("min", min)
                    .setParameter("max", max)
                    .getResultList();
        }
    }

    public Optional<Sketch> findMostExpensive() {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                            "FROM Sketch s ORDER BY s.approximateCost DESC",
                            Sketch.class)
                    .setMaxResults(1)
                    .getResultStream()
                    .findFirst();
        }
    }

    public void increaseCostByPercent(BigDecimal percent) {
        EntityManager em = HibernateUtil.createEntityManager();
        jakarta.persistence.EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.createQuery(
                            "UPDATE Sketch s SET s.approximateCost = s.approximateCost * (1 + :percent / 100)")
                    .setParameter("percent", percent)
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