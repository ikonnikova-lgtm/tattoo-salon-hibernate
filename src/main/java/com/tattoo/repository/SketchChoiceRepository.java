package com.tattoo.repository;

import com.tattoo.entity.SketchChoice;
import com.tattoo.util.HibernateUtil;
import jakarta.persistence.EntityManager;
import java.util.List;

public class SketchChoiceRepository extends GenericRepository<SketchChoice, Integer> {

    public SketchChoiceRepository() {
        super(SketchChoice.class);
    }

    public List<SketchChoice> findByClientId(Integer clientId) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                            "FROM SketchChoice sc JOIN FETCH sc.sketch WHERE sc.client.id = :clientId",
                            SketchChoice.class)
                    .setParameter("clientId", clientId)
                    .getResultList();
        }
    }

    public List<SketchChoice> findBySketchId(Integer sketchId) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                            "FROM SketchChoice sc JOIN FETCH sc.client WHERE sc.sketch.id = :sketchId",
                            SketchChoice.class)
                    .setParameter("sketchId", sketchId)
                    .getResultList();
        }
    }

    public List<Object[]> countChoicesPerSketch() {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                            "SELECT s.complexity, COUNT(sc) FROM SketchChoice sc " +
                                    "JOIN sc.sketch s GROUP BY s.complexity ORDER BY COUNT(sc) DESC",
                            Object[].class)
                    .getResultList();
        }
    }
}