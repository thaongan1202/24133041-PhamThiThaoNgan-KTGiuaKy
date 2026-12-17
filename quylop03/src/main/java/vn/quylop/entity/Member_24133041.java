package vn.quylop.entity;

import jakarta.persistence.*;

@Entity(name = "Member")
@Table(name = "member_account")
public class Member_24133041 {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String username;
    private String fullName;
    private String email;
    private String passwordHash;
    private boolean admin;

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public void setUsername(String value) { username = value; }
    public String getFullName() { return fullName; }
    public void setFullName(String value) { fullName = value; }
    public String getEmail() { return email; }
    public void setEmail(String value) { email = value; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String value) { passwordHash = value; }
    public boolean isAdmin() { return admin; }
    public void setAdmin(boolean value) { admin = value; }
}
