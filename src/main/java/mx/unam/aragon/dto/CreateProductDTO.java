package mx.unam.aragon.dto;

import lombok.Data;

@Data
public class CreateProductDTO {
    private String name;
    private String sku;
    private Float salePrice;
    private Float costPrice;
    private Integer stock;
}
