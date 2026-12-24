package app.aman.BookHaven.service;

import app.aman.BookHaven.entity.Hotel;
import app.aman.BookHaven.entity.User;
import app.aman.BookHaven.entity.enums.Role;
import org.springframework.stereotype.Service;

import static app.aman.BookHaven.util.AppUtils.getCurrentUser;

@Service
public class HotelAccessService {

    public void requireManagementAccess(Hotel hotel) {
        User user = getCurrentUser();
        boolean isPlatformManager = user.getRoles().contains(Role.HOTEL_MANAGER);
        boolean isHotelOwner = user.getRoles().contains(Role.HOTEL_OWNER) && user.equals(hotel.getOwner());
        if (!isPlatformManager && !isHotelOwner) {
            throw new org.springframework.security.access.AccessDeniedException("You do not have access to manage this hotel");
        }
    }
}
