package mx.unam.aragon.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Set;
import java.util.prefs.Preferences;

@Entity
@Table(name = "user")
@Data
public class UserEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "UserID")
    private Integer id;

    @Column(unique = true, nullable = false, name = "Username")
    private String username;

    @Column(nullable = false, name = "Password_Hash")
    private String password;

    @Column(nullable = false, name = "ENABLED")
    private boolean enabled;

    @Column(unique = true, nullable = false, name = "Email")
    private String email;

    @Column(nullable = false, name = "Full_Name")
    private String name;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "User_Role",
            joinColumns = @JoinColumn(name = "UserID",
                    referencedColumnName = "UserID"),
            inverseJoinColumns = @JoinColumn(name = "RoleID",
                    referencedColumnName = "RoleID")
    )
    private Set<RoleEntity> roles;
}
