package com.tattoo.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "session_material", schema = "salon")
public class SessionMaterial {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_session", nullable = false)
    private Session session;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_material", nullable = false)
    private Material material;

    @Column(nullable = false)
    private Integer count;

    protected SessionMaterial() {}

    public SessionMaterial(Session session, Material material, Integer count) {
        this.session = session;
        this.material = material;
        this.count = count;
    }

    // Геттеры и сеттеры
    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Session getSession() { return session; }
    public void setSession(Session session) { this.session = session; }
    public Material getMaterial() { return material; }
    public void setMaterial(Material material) { this.material = material; }
    public Integer getCount() { return count; }
    public void setCount(Integer count) { this.count = count; }

    @Override
    public String toString() {
        return String.format("SessionMaterial{id=%d, session=%s, material=%s, count=%d}",
                id,
                session != null ? session.getId() : "?",
                material != null ? material.getName() : "null",
                count);
    }
}