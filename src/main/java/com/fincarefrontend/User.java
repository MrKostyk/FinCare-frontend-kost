package com.fincarefrontend;

public class User {
    private long id;
    private String email;
    private String firstName;
    private String lastName;
    private String role;
    private String status;
    private String createdAt;

    public User() {}

    public User(long id, String email, String firstName, String lastName, String role, String status, String createdAt) {
        this.id = id;
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.role = role;
        this.status = status;
        this.createdAt = createdAt;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    public String getFullName() { String name = ((firstName == null ? "" : firstName) + " " + (lastName == null ? "" : lastName)).trim(); return name.isEmpty() ? "—" : name; }
}
