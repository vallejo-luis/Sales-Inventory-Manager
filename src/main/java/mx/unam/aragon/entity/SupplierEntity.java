package mx.unam.aragon.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.Set;

@Entity
@Table(name = "supplier")
@Data
public class SupplierEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "SupplierID")
    private Integer id;

    @Column(unique = true, nullable = false, name = "Name")
    private String Name;

    @Column(nullable = false, name = "Contact_Person")
    private String ContactPerson;

    @Column(nullable = false, name = "Phone_Number")
    private String PhoneNumber;

    @Column(nullable = false, unique = true, name = "Email")
    private String Email;


    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "product_supplier",
            joinColumns = @JoinColumn(name = "SupplierID",
                    referencedColumnName = "SupplierID"),
            inverseJoinColumns = @JoinColumn(name = "ProductID",
                    referencedColumnName = "ProductID")
    )
    private Set<ProductEntity> products;
}
