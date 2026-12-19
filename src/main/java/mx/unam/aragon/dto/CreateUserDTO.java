package mx.unam.aragon.dto;

import lombok.Data;

import java.util.Set;

@Data
public class CreateUserDTO {
    private String username;
    private String password;
    private String email;
    private String fullname;
    private Set<String> roles;
}
