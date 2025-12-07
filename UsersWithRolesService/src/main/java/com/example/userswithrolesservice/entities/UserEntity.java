package com.example.userswithrolesservice.entities;

import jakarta.persistence.*;

import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "USERS")
public class UserEntity {

    @Id
    private String email;

    private String name;

    private String password;

    private OffsetDateTime registrationTimestamp;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "USERS_ROLES",
            joinColumns = @JoinColumn(name = "USER_EMAIL"),
            inverseJoinColumns = @JoinColumn(name = "ROLE_NAME")
    )
    private Set<RoleEntity> roles = new HashSet<>();

    public UserEntity() {}

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public OffsetDateTime getRegistrationTimestamp() { return registrationTimestamp; }
    public void setRegistrationTimestamp(OffsetDateTime registrationTimestamp) {
        this.registrationTimestamp = registrationTimestamp;
    }

    public Set<RoleEntity> getRoles() { return roles; }
    public void setRoles(Set<RoleEntity> roles) { this.roles = roles; }
}
