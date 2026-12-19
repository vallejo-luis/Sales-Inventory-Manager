package mx.unam.aragon.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "purchase")
@Data
public class PurchaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "PurchaseID")
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "ClientID")
    private ClientEntity client;

    @ManyToOne
    @JoinColumn(name = "UserID")
    private SupplierEntity supplier;

    @Column(nullable = false, name = "Total_Amount")
    private double totalAmount;

    @Column(nullable = false, name = "Payment_Method")
    private String paymentMethod;

}
