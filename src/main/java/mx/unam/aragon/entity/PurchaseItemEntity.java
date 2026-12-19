package mx.unam.aragon.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "purchase_item")
@Data
public class PurchaseItemEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "Purchase_ItemID")
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "ProductID")
    private ProductEntity product;

    @ManyToOne
    @JoinColumn(name = "PurchaseID")
    private PurchaseEntity purchase;

    @Column(nullable = false, name = "Quantity")
    private int quantity;
}
