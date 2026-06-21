package com.tattoo.repository;

import com.tattoo.entity.Master;
import com.tattoo.util.HibernateUtil;
import jakarta.persistence.EntityManager;
import java.util.List;
import java.util.Optional;

public class MasterRepository extends GenericRepository<Master, Integer> {

    public MasterRepository() {
        super(Master.class);
    }

    public Optional<Master> findByFullName(String firstName, String lastName) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                            "FROM Master m WHERE m.firstName = :firstName AND m.lastName = :lastName",
                            Master.class)
                    .setParameter("firstName", firstName)
                    .setParameter("lastName", lastName)
                    .getResultStream()
                    .findFirst();
        }
    }

    public List<Master> findByWorkScheduleContaining(String day) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                            "FROM Master m WHERE m.workSchedule LIKE :day ORDER BY m.id",
                            Master.class)
                    .setParameter("day", "%" + day + "%")
                    .getResultList();
        }
    }

    public List<Master> findMastersWithStyleCount() {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                            "SELECT DISTINCT m FROM Master m LEFT JOIN FETCH m.styles ORDER BY m.id",
                            Master.class)
                    .getResultList();
        }
    }
}