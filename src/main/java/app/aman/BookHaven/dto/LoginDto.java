package app.aman.BookHaven.dto;

import app.aman.BookHaven.entity.enums.Role;
import lombok.Data;

@Data
public class LoginDto {
    private String email;
    private String password;
    private Role requestedRole;
}
