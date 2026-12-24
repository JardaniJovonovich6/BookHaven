package app.aman.BookHaven.dto;

import app.aman.BookHaven.entity.enums.Role;
import lombok.Data;

@Data
public class SignUpRequestDto {
    private String email;
    private String password;
    private String name;
    private Role requestedRole;
}
