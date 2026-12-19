package mx.unam.aragon.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "product")
@Data
public class ProductEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ProductID")
    private Long id;

    @Column(nullable = false, name = "Name")
    private String name;

    @Column(nullable = false, name = "SKU")
    private String sku;

    @Column(nullable = false, name = "Sale_Price")
    private Float SalePrice;

    @Column(nullable = false, name = "Cost_Price")
    private Float CostPrice;

    @Column(nullable = false, name = "Stock")
    private Integer stock;
}
