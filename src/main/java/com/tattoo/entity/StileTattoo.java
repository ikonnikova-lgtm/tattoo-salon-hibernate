package com.tattoo.entity;

import jakarta.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "stile_tattoo", schema = "salon",
        uniqueConstraints = @UniqueConstraint(columnNames = {"id_master", "name_stile"}))
public class StileTattoo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_master", nullable = false)
    private Master master;

    @Column(name = "name_stile", nullable = false, length = 100)
    private String name;

    @Column(name = "using_different_colors", nullable = false)
    private Boolean usingDifferentColors;

    protected StileTattoo() {}

    public StileTattoo(Master master, String name, Boolean usingDifferentColors) {
        this.master = master;
        this.name = name;
        this.usingDifferentColors = usingDifferentColors;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Master getMaster() { return master; }
    public void setMaster(Master master) { this.master = master; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public Boolean getUsingDifferentColors() { return usingDifferentColors; }
    public void setUsingDifferentColors(Boolean usingDifferentColors) { this.usingDifferentColors = usingDifferentColors; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof StileTattoo s)) return false;
        return Objects.equals(id, s.id);
    }

    @Override
    public int hashCode() { return Objects.hashCode(id); }

    @Override
    public String toString() {
        return String.format("StileTattoo{id=%d, name='%s', colors=%s}", id, name, usingDifferentColors);
    }
}