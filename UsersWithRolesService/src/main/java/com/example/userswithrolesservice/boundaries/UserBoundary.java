package com.example.userswithrolesservice.boundaries;

import java.time.OffsetDateTime;
import java.util.List;

public class UserBoundary {
    private String email;
    private String name;
    private OffsetDateTime registrationTimestamp;
    private List<String> roles;

    public UserBoundary() {}

    public UserBoundary(String email, String name,
                        OffsetDateTime registrationTimestamp,
                        List<String> roles) {
        this.email = email;
        this.name = name;
        this.registrationTimestamp = registrationTimestamp;
        this.roles = roles;
    }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public OffsetDateTime getRegistrationTimestamp() { return registrationTimestamp; }
    public void setRegistrationTimestamp(OffsetDateTime registrationTimestamp) {
        this.registrationTimestamp = registrationTimestamp;
    }
    public List<String> getRoles() { return roles; }
    public void setRoles(List<String> roles) { this.roles = roles; }
}
