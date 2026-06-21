package com.tattoo.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.*;

@Entity
@Table(name = "session", schema = "salon")
public class Session {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_client", nullable = false)
    private Client client;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_master", nullable = false)
    private Master master;

    @Column(name = "start_timestamp", nullable = false)
    private OffsetDateTime startTimestamp;

    @Column(name = "end_timestamp", nullable = false)
    private OffsetDateTime endTimestamp;

    @Column(name = "total_cost", nullable = false, precision = 12, scale = 2)
    private BigDecimal totalCost;

    @OneToMany(mappedBy = "session", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<SessionMaterial> materials = new HashSet<>();

    protected Session() {}

    public Session(Client client, Master master, OffsetDateTime startTimestamp,
                   OffsetDateTime endTimestamp, BigDecimal totalCost) {
        this.client = client;
        this.master = master;
        this.startTimestamp = startTimestamp;
        this.endTimestamp = endTimestamp;
        this.totalCost = totalCost;
    }

    public void addMaterial(SessionMaterial material) {
        materials.add(material);
        material.setSession(this);
    }

    public void removeMaterial(SessionMaterial material) {
        materials.remove(material);
        material.setSession(null);
    }

    // Геттеры и сеттеры
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Client getClient() { return client; }
    public void setClient(Client client) { this.client = client; }
    public Master getMaster() { return master; }
    public void setMaster(Master master) { this.master = master; }
    public OffsetDateTime getStartTimestamp() { return startTimestamp; }
    public void setStartTimestamp(OffsetDateTime startTimestamp) { this.startTimestamp = startTimestamp; }
    public OffsetDateTime getEndTimestamp() { return endTimestamp; }
    public void setEndTimestamp(OffsetDateTime endTimestamp) { this.endTimestamp = endTimestamp; }
    public BigDecimal getTotalCost() { return totalCost; }
    public void setTotalCost(BigDecimal totalCost) { this.totalCost = totalCost; }
    public Set<SessionMaterial> getMaterials() { return materials; }
    public void setMaterials(Set<SessionMaterial> materials) { this.materials = materials; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Session s)) return false;
        return Objects.equals(id, s.id);
    }

    @Override
    public int hashCode() { return Objects.hashCode(id); }

    @Override
    public String toString() {
        return String.format("Session{id=%d, client='%s', master='%s', cost=%s}",
                id,
                client != null ? client.getFullName() : "?",
                master != null ? master.getFullName() : "?",
                totalCost);
    }
}