package com.tattoo.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.Objects;

@Entity
@Table(name = "sketch", schema = "salon")
public class Sketch {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "complexity_of_sketch", nullable = false, length = 200)
    private String complexity;

    @Column(name = "approximate_cost", nullable = false, precision = 12, scale = 2)
    private BigDecimal approximateCost;

    protected Sketch() {}

    public Sketch(String complexity, BigDecimal approximateCost) {
        this.complexity = complexity;
        this.approximateCost = approximateCost;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getComplexity() { return complexity; }
    public void setComplexity(String complexity) { this.complexity = complexity; }
    public BigDecimal getApproximateCost() { return approximateCost; }
    public void setApproximateCost(BigDecimal approximateCost) { this.approximateCost = approximateCost; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Sketch s)) return false;
        return Objects.equals(id, s.id);
    }

    @Override
    public int hashCode() { return Objects.hashCode(id); }

    @Override
    public String toString() {
        return String.format("Sketch{id=%d, complexity='%s', cost=%s}", id, complexity, approximateCost);
    }
}