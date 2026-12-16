package com.sagun.url_shortener.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "users")
public class User extends  BaseEntity {

    @Column(name = "username",length = 30,nullable = false)
    private String username;

    @Column(name = "first_name",length = 50,nullable = false)
    private String firstName;

    @Column(name = "middle_name",length = 50,nullable = false)
    private String middleName;

    @Column(name = "last_name",length = 50,nullable = false)
    private String lastName;

    @Column(name = "email",nullable = false, unique = true)
    private String email;

    @Column(name = "password_hash",columnDefinition = "TEXT", nullable = false)
    private String passwordHash;

    @OneToMany(mappedBy = "user",cascade = CascadeType.ALL,orphanRemoval = true)
    private List<Url> urls = new ArrayList<>();

}
