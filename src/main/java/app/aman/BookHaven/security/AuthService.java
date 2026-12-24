package app.aman.BookHaven.security;

import app.aman.BookHaven.dto.LoginDto;
import app.aman.BookHaven.dto.SignUpRequestDto;
import app.aman.BookHaven.dto.UserDto;
import app.aman.BookHaven.entity.User;
import app.aman.BookHaven.entity.enums.Role;
import app.aman.BookHaven.exception.ResourceNotFoundException;
import app.aman.BookHaven.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.event.EventListener;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.security.authentication.AuthenticationServiceException;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JWTService jwtService;

    @Value("${admin.email}")
    private String managerEmail;

    @Value("${admin.password}")
    private String managerPassword;

    public UserDto signUp(SignUpRequestDto signUpRequestDto) {

        User user = userRepository.findByEmail(signUpRequestDto.getEmail()).orElse(null);

        if (user != null) {
            throw new RuntimeException("User is already present with same email id");
        }

        User newUser = modelMapper.map(signUpRequestDto, User.class);
        Role requestedRole = signUpRequestDto.getRequestedRole() == null ? Role.GUEST : signUpRequestDto.getRequestedRole();
        if (requestedRole == Role.HOTEL_MANAGER) {
            throw new IllegalArgumentException("Hotel manager accounts are created by the system administrator");
        }
        newUser.setRoles(Set.of(requestedRole));
        newUser.setPassword(passwordEncoder.encode(signUpRequestDto.getPassword()));
        newUser = userRepository.save(newUser);

        return modelMapper.map(newUser, UserDto.class);
    }

    public String[] login(LoginDto loginDto) {
        Authentication authentication = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                loginDto.getEmail(), loginDto.getPassword()
        ));

        User user = (User) authentication.getPrincipal();

        if (loginDto.getRequestedRole() == null || !user.getRoles().contains(loginDto.getRequestedRole())) {
            throw new AuthenticationServiceException("This account does not have the selected role");
        }

        String[] arr = new String[2];
        arr[0] = jwtService.generateAccessToken(user);
        arr[1] = jwtService.generateRefreshToken(user);

        return arr;
    }

    public String refreshToken(String refreshToken) {
        Long id = jwtService.getUserIdFromToken(refreshToken);

        User user = userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User not found with id: "+id));
        return jwtService.generateAccessToken(user);
    }

    @EventListener(ApplicationReadyEvent.class)
    public void createManagerAccount() {
        if (userRepository.findByEmail(managerEmail).isPresent()) {
            return;
        }
        User manager = new User();
        manager.setName("Platform Manager");
        manager.setEmail(managerEmail);
        manager.setPassword(passwordEncoder.encode(managerPassword));
        manager.setRoles(Set.of(Role.HOTEL_MANAGER));
        userRepository.save(manager);
    }
}
