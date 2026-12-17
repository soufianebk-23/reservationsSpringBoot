package be.iccbxl.pid.reservationsspringboot.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String login;

    @Column(nullable = false)
    private String password;

    private String firstname;
    private String lastname;

    @Column(unique = true, nullable = false)
    private String email;

    private String langue;

    @Enumerated(EnumType.STRING)
    private UserRole role;

    private LocalDateTime created_at = LocalDateTime.now();

    @Setter(AccessLevel.NONE)
    @ManyToMany(mappedBy = "users")
    private List<Role> roles = new ArrayList<>();

    @Setter(AccessLevel.NONE)
    @ManyToMany(mappedBy = "users")
    private List<Representation> representations = new ArrayList<>();

    public User addRepresentation(Representation representation) {
        representation.addUser(this);
        return this;
    }

    public User removeRepresentation(Representation representation) {
        representation.removeUser(this);
        return this;
    }

    public User addRole(Role role) {
        role.addUser(this);
        return this;
    }

    public User removeRole(Role role) {
        role.removeUser(this);
        return this;
    }

    @Override
    public String toString() {
        return login + " (" + firstname + " " + lastname + " - " + role + ")";
    }
}