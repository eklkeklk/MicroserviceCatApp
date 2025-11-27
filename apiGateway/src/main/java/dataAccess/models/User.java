package dataAccess.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.sql.Date;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "username")
    private String username;

    @Column(name = "password")
    private String password;

    @Temporal(TemporalType.DATE)
    @Column(nullable = true)
    private Date dateOfBirth;

    @Enumerated(EnumType.STRING)
    private Role role;

    private Long ownerId;

    public User(Long id, String username, String password, Date date, Role role) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.dateOfBirth = date;
        this.role = role;
    }

}
