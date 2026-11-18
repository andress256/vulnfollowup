package es.dam.vulnfollowup.model;

import jakarta.persistence.*;

@Entity
@Table(name = "asset")
public class Asset {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 120)
    private String name;

    @Column(nullable = false, length = 50)
    private String type;

    @Column(nullable = false, length = 80)
    private String owner;

    @Column(nullable = false, length = 30)
    private String environment;

    @Column(nullable = false)
    private boolean active = true;

    protected Asset() {
    }

    public Asset(String name, String type, String owner, String environment) {
        this.name = name;
        this.type = type;
        this.owner = owner;
        this.environment = environment;
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getType() { return type; }
    public String getOwner() { return owner; }
    public String getEnvironment() { return environment; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
