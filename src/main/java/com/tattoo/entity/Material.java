package com.tattoo.entity;

import jakarta.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "material", schema = "salon")
public class Material {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "name_material", nullable = false, length = 100)
    private String name;

    @Column(nullable = false)
    private Short amount = 0;

    protected Material() {}

    public Material(String name, Short amount) {
        this.name = name;
        this.amount = amount;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Short getAmount() { return amount; }
    public void setAmount(Short amount) { this.amount = amount; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Material m)) return false;
        return Objects.equals(id, m.id);
    }

    @Override
    public int hashCode() { return Objects.hashCode(id); }

    @Override
    public String toString() {
        return String.format("Material{id=%d, name='%s', amount=%d}", id, name, amount);
    }
}