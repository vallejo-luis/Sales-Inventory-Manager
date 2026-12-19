package mx.unam.aragon.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "payment_method")
@Data
public class PaymentMethodEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Payment_MethodID")
    private Integer id;

    @Column(nullable = false, name = "Name")
    private String name;
}
