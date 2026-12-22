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
import jakarta.persistence.Table;

import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "organizer_profiles")
public class OrganizerProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "organization_name", nullable = false)
    private String organizationName;

    @Column(name = "email", nullable = false, unique = true)
    private String email;

    @Column(name = "mission", nullable = false, length = 1000)
    private String mission;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "organizer_profile_causes", joinColumns = @JoinColumn(name = "profile_id"))
    @Column(name = "cause", nullable = false)
    private Set<String> causes = new LinkedHashSet<>();

    protected OrganizerProfile() {
    }

    public OrganizerProfile(String organizationName, String email, String mission, Set<String> causes) {
        this.organizationName = organizationName;
        this.email = email;
        this.mission = mission;
        this.causes = causes == null ? new LinkedHashSet<>() : new LinkedHashSet<>(causes);
    }

    public Long getId() {
        return id;
    }

    public String getOrganizationName() {
        return organizationName;
    }

    public void setOrganizationName(String organizationName) {
        this.organizationName = organizationName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMission() {
        return mission;
    }

    public void setMission(String mission) {
        this.mission = mission;
    }

    public Set<String> getCauses() {
        return causes;
    }

    public void setCauses(Set<String> causes) {
        this.causes = causes == null ? new LinkedHashSet<>() : new LinkedHashSet<>(causes);
    }
}
