package com.tattoo.repository;

import com.tattoo.entity.Material;
import com.tattoo.util.HibernateUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.util.List;
import java.util.Optional;

public class MaterialRepository extends GenericRepository<Material, Integer> {

    public MaterialRepository() {
        super(Material.class);
    }

    public Optional<Material> findByName(String name) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                            "FROM Material m WHERE m.name = :name",
                            Material.class)
                    .setParameter("name", name)
                    .getResultStream()
                    .findFirst();
        }
    }

    public List<Material> findByAmountLessThan(short threshold) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                            "FROM Material m WHERE m.amount < :threshold ORDER BY m.amount",
                            Material.class)
                    .setParameter("threshold", threshold)
                    .getResultList();
        }
    }

    public List<Material> findByAmountGreaterThan(short threshold) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                            "FROM Material m WHERE m.amount > :threshold ORDER BY m.amount DESC",
                            Material.class)
                    .setParameter("threshold", threshold)
                    .getResultList();
        }
    }

    public void decreaseAmount(int materialId, int count) {
        EntityManager em = HibernateUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Material material = em.find(Material.class, materialId);
            if (material != null) {
                short newAmount = (short) (material.getAmount() - count);
                if (newAmount < 0) {
                    throw new IllegalStateException("Недостаточно материала на складе");
                }
                material.setAmount(newAmount);
            }
            tx.commit();
        } catch (Exception e) {
            if (tx.isActive()) tx.rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    public void increaseAmount(int materialId, int count) {
        EntityManager em = HibernateUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Material material = em.find(Material.class, materialId);
            if (material != null) {
                material.setAmount((short) (material.getAmount() + count));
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