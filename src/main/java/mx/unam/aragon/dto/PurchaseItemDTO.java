package mx.unam.aragon.dto;

import lombok.Data;

@Data
public class PurchaseItemDTO {
    private Long purchaseItemID;
    private Long purchaseID;
    private Long productID;
    private Integer quantity;

}
