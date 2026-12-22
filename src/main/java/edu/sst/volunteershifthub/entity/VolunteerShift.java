package edu.sst.volunteershifthub.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "volunteer_shifts")
public class VolunteerShift {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "title", nullable = false)
    private String title;

    @Column(name = "description", nullable = false, length = 2000)
    private String description;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "volunteer_shift_tags", joinColumns = @JoinColumn(name = "shift_id"))
    @Column(name = "tag", nullable = false)
    private Set<String> causeTags = new LinkedHashSet<>();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private OrganizerProfile owner;

    protected VolunteerShift() {
    }

    public VolunteerShift(String title, String description, Set<String> causeTags, OrganizerProfile owner) {
        this.title = title;
        this.description = description;
        this.causeTags = causeTags == null ? new LinkedHashSet<>() : new LinkedHashSet<>(causeTags);
        this.owner = owner;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Set<String> getCauseTags() {
        return causeTags;
    }

    public void setCauseTags(Set<String> causeTags) {
        this.causeTags = causeTags == null ? new LinkedHashSet<>() : new LinkedHashSet<>(causeTags);
    }

    public OrganizerProfile getOwner() {
        return owner;
    }

    public void setOwner(OrganizerProfile owner) {
        this.owner = owner;
    }
}
