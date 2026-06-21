package com.tattoo.repository;

import com.tattoo.entity.Client;
import com.tattoo.util.HibernateUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class ClientRepository extends GenericRepository<Client, Integer> {

    public ClientRepository() {
        super(Client.class);
    }

    public Optional<Client> findByFullName(String firstName, String lastName) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                            "FROM Client c WHERE c.firstName = :firstName AND c.lastName = :lastName",
                            Client.class)
                    .setParameter("firstName", firstName)
                    .setParameter("lastName", lastName)
                    .getResultStream()
                    .findFirst();
        }
    }

    public List<Client> findByStatus(String status) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            return em.createQuery(
                            "FROM Client c WHERE c.statusTattoo = :status ORDER BY c.id",
                            Client.class)
                    .setParameter("status", status)
                    .getResultList();
        }
    }

    public List<Client> findYoungerThan(int age) {
        try (EntityManager em = HibernateUtil.createEntityManager()) {
            LocalDate threshold = LocalDate.now().minusYears(age);
            return em.createQuery(
                            "FROM Client c WHERE c.birthDate > :threshold ORDER BY c.birthDate DESC",
                            Client.class)
                    .setParameter("threshold", threshold)
                    .getResultList();
        }
    }

    public void updateStatus(int clientId, String newStatus) {
        EntityManager em = HibernateUtil.createEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Client client = em.find(Client.class, clientId);
            if (client != null) {
                client.setStatusTattoo(newStatus);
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