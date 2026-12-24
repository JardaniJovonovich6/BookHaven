package app.aman.BookHaven.service;

import app.aman.BookHaven.entity.Hotel;
import app.aman.BookHaven.entity.User;
import app.aman.BookHaven.entity.enums.Role;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HotelAccessServiceTest {

    private final HotelAccessService hotelAccessService = new HotelAccessService();

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void requireManagementAccess_whenPlatformManagerAccessesAnotherOwnersHotel_allowsAccess() {
        authenticate(user(1L, Role.HOTEL_MANAGER));
        Hotel hotel = hotelOwnedBy(user(2L, Role.HOTEL_OWNER));

        assertDoesNotThrow(() -> hotelAccessService.requireManagementAccess(hotel));
    }

    @Test
    void requireManagementAccess_whenHotelOwnerAccessesOwnedHotel_allowsAccess() {
        User owner = user(2L, Role.HOTEL_OWNER);
        authenticate(owner);

        assertDoesNotThrow(() -> hotelAccessService.requireManagementAccess(hotelOwnedBy(owner)));
    }

    @Test
    void requireManagementAccess_whenGuestAccessesHotel_deniesAccess() {
        authenticate(user(3L, Role.GUEST));

        assertThrows(AccessDeniedException.class,
                () -> hotelAccessService.requireManagementAccess(hotelOwnedBy(user(2L, Role.HOTEL_OWNER))));
    }

    private void authenticate(User user) {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities()));
    }

    private User user(Long id, Role role) {
        User user = new User();
        user.setId(id);
        user.setRoles(Set.of(role));
        return user;
    }

    private Hotel hotelOwnedBy(User owner) {
        Hotel hotel = new Hotel();
        hotel.setOwner(owner);
        return hotel;
    }
}
