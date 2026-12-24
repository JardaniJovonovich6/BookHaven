package app.aman.BookHaven.dto;

import app.aman.BookHaven.entity.enums.Gender;
import app.aman.BookHaven.entity.enums.Role;
import lombok.Data;

import java.time.LocalDate;
import java.util.Set;

@Data
public class UserDto {
    private Long id;
    private String email;
    private String name;
    private Gender gender;
    private LocalDate dateOfBirth;
    private Set<Role> roles;
}
