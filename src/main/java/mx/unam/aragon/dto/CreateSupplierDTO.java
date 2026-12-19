package mx.unam.aragon.dto;

import lombok.Data;

@Data
public class CreateSupplierDTO {
    private String name;
    private String contactPerson;
    private String email;
    private String number;
}
