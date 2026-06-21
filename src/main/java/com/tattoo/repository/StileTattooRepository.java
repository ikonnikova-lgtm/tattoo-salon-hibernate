package com.tattoo.repository;

import com.tattoo.entity.StileTattoo;
import com.tattoo.util.HibernateUtil;
import jakarta.persistence.EntityManager;
import java.util.List;

public class StileTattooRepository extends GenericRepository<StileTattoo, Integer> {

    public StileTattooRepository() {
        super(StileTattoo.class);
    }

    public List<StileTattoo> findByMasterId(Integer masterId) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                            "FROM StileTattoo st JOIN FETCH st.master WHERE st.master.id = :masterId ORDER BY st.name",
                            StileTattoo.class)
                    .setParameter("masterId", masterId)
                    .getResultList();
        }
    }

    public List<StileTattoo> findByUsingColors(Boolean usingColors) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                            "FROM StileTattoo st JOIN FETCH st.master WHERE st.usingDifferentColors = :usingColors ORDER BY st.name",
                            StileTattoo.class)
                    .setParameter("usingColors", usingColors)
                    .getResultList();
        }
    }

    public List<Object[]> countStylesPerMaster() {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                            "SELECT m.firstName || ' ' || m.lastName, COUNT(st) FROM StileTattoo st " +
                                    "JOIN st.master m GROUP BY m.firstName, m.lastName ORDER BY COUNT(st) DESC",
                            Object[].class)
                    .getResultList();
        }
    }

    public void deleteByMasterId(Integer masterId) {
        EntityManager em = HibernateUtil.createEntityManager();
        jakarta.persistence.EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.createQuery("DELETE FROM StileTattoo st WHERE st.master.id = :masterId")
                    .setParameter("masterId", masterId)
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