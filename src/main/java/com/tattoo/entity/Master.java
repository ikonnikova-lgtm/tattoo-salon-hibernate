package com.tattoo.entity;

import jakarta.persistence.*;
import java.util.*;

@Entity
@Table(name = "master", schema = "salon")
public class Master {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @Column(name = "work_schedule", nullable = false)
    private String workSchedule;

    @OneToMany(mappedBy = "master", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Set<StileTattoo> styles = new HashSet<>();

    protected Master() {}

    public Master(String firstName, String lastName, String workSchedule) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.workSchedule = workSchedule;
    }

    public void addStyle(StileTattoo style) {
        styles.add(style);
        style.setMaster(this);
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getWorkSchedule() { return workSchedule; }
    public void setWorkSchedule(String workSchedule) { this.workSchedule = workSchedule; }
    public Set<StileTattoo> getStyles() { return styles; }
    public void setStyles(Set<StileTattoo> styles) { this.styles = styles; }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Master m)) return false;
        return Objects.equals(id, m.id);
    }

    @Override
    public int hashCode() { return Objects.hashCode(id); }

    @Override
    public String toString() {
        return String.format("Master{id=%d, name='%s %s'}", id, firstName, lastName);
    }
}