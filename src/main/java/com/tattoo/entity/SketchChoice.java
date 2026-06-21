package com.tattoo.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "sketch_choice", schema = "salon")
public class SketchChoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_choice")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_client", nullable = false)
    private Client client;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_sketch")
    private Sketch sketch;

    protected SketchChoice() {}

    public SketchChoice(Client client, Sketch sketch) {
        this.client = client;
        this.sketch = sketch;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Client getClient() { return client; }
    public void setClient(Client client) { this.client = client; }
    public Sketch getSketch() { return sketch; }
    public void setSketch(Sketch sketch) { this.sketch = sketch; }

    @Override
    public String toString() {
        return String.format("SketchChoice{id=%d, client=%s, sketch=%s}",
                id,
                client != null ? client.getFullName() : "?",
                sketch != null ? sketch.getId() : "null");
    }
}