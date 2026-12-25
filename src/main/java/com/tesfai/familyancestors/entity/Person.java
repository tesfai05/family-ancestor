package com.tesfai.familyancestors.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "PERSON")
@Getter
@Setter
@NoArgsConstructor
public class Person {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "FIRST_NAME", nullable = false, length = 100)
    private String firstName;

    @Column(name = "GENDER", length = 10)
    private String gender;

    // Self-referencing relationship: father
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "FATHER_ID")
    private Person father;

    // Self-referencing relationship: mother
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MOTHER_ID")
    private Person mother;

    @Column(name = "BIOGRAPHY", columnDefinition = "TEXT")
    private String biography;

    @Column(name = "PROFILE_PHOTO")
    private String profilePhoto;

    @Column(name = "CREATED_AT", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "UPDATED_AT", nullable = false)
    private LocalDateTime updatedAt;

    // Spouse relationship
    @ManyToMany
    @JoinTable(
            name = "PERSON_SPOUSE",
            joinColumns = @JoinColumn(name = "PERSON_ID"),
            inverseJoinColumns = @JoinColumn(name = "SPOUSE_ID"),
            uniqueConstraints = @UniqueConstraint(
                    columnNames = {"PERSON_ID", "SPOUSE_ID"}
            )
    )
    private Set<Person> spouses = new HashSet<>();

    @PrePersist
    public void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = LocalDateTime.now();
    }
}

