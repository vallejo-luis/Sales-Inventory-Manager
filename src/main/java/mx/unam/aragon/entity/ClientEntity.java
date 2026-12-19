package mx.unam.aragon.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "client")
@Data
public class ClientEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ClientID")
    private Long id;

    @Column(nullable = false, name = "First_Name")
    private String FirstName;

    @Column(nullable = false, name = "Last_Name")
    private String LastName;

    @Column(nullable = false, unique = true, name = "Email")
    private String Email;

    @Column(unique = true, name = "Phone_Number")
    private String PhoneNumber;
}
