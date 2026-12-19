package mx.unam.aragon.dto;

import lombok.Data;

import java.util.List;

@Data
public class PurchaseDTO {
    private List<PurchaseItemDTO> items;
    private Long clientID;
    private String paymentMethod;

    @Data
    public static class PurchaseItemDTO {
        private Long productID;
        private Integer quantity;
    }
}
