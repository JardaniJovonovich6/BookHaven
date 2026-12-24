package app.aman.BookHaven.config;

import app.aman.BookHaven.entity.Hotel;
import app.aman.BookHaven.entity.HotelContactInfo;
import app.aman.BookHaven.entity.Room;
import app.aman.BookHaven.entity.User;
import app.aman.BookHaven.entity.enums.Gender;
import app.aman.BookHaven.entity.enums.Role;
import app.aman.BookHaven.repository.HotelRepository;
import app.aman.BookHaven.repository.RoomRepository;
import app.aman.BookHaven.repository.UserRepository;
import app.aman.BookHaven.service.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@Order(2)
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "demo-data", name = "enabled", havingValue = "true")
public class DemoCatalogInitializer implements CommandLineRunner {

    private static final List<String> HOTEL_IMAGES = List.of(
            "https://images.unsplash.com/photo-1566073771259-6a8506099945?auto=format&fit=crop&w=1200&q=80",
            "https://images.unsplash.com/photo-1582719478250-c89cae4dc85b?auto=format&fit=crop&w=1200&q=80",
            "https://images.unsplash.com/photo-1571896349842-33c89424de2d?auto=format&fit=crop&w=1200&q=80",
            "https://images.unsplash.com/photo-1542314831-068cd1dbfeeb?auto=format&fit=crop&w=1200&q=80",
            "https://images.unsplash.com/photo-1520250497591-112f2f40a3f4?auto=format&fit=crop&w=1200&q=80",
            "https://images.unsplash.com/photo-1568084680786-a84f91d1153c?auto=format&fit=crop&w=1200&q=80",
            "https://images.unsplash.com/photo-1551882547-ff40c63fe5fa?auto=format&fit=crop&w=1200&q=80"
    );
    private static final List<String> ROOM_IMAGES = List.of(
            "https://images.unsplash.com/photo-1618773928121-c32242e63f39?auto=format&fit=crop&w=1200&q=80",
            "https://images.unsplash.com/photo-1590490360182-c33d57733427?auto=format&fit=crop&w=1200&q=80",
            "https://images.unsplash.com/photo-1566665797739-1674de7a421a?auto=format&fit=crop&w=1200&q=80",
            "https://images.unsplash.com/photo-1540518614846-7eded433c457?auto=format&fit=crop&w=1200&q=80",
            "https://images.unsplash.com/photo-1560185007-c5ca9d2c014d?auto=format&fit=crop&w=1200&q=80",
            "https://images.unsplash.com/photo-1631049307264-da0ec9d70304?auto=format&fit=crop&w=1200&q=80"
    );

    private final UserRepository userRepository;
    private final HotelRepository hotelRepository;
    private final RoomRepository roomRepository;
    private final InventoryService inventoryService;
    private final PasswordEncoder passwordEncoder;
    private final TransactionTemplate transactions;

    @Value("${demo-data.owner-password:owner211}")
    private String ownerPassword;

    @Value("${demo-data.guest-password:guest211}")
    private String guestPassword;

    @Override
    public void run(String... args) {
        List<User> owners = ownerProfiles();
        createGuestProfiles();
        Set<String> existingHotelNames = hotelRepository.findAll().stream()
                .map(Hotel::getName)
                .collect(Collectors.toSet());

        for (int index = 0; index < HOTEL_SEEDS.size(); index++) {
            HotelSeed seed = HOTEL_SEEDS.get(index);
            if (existingHotelNames.contains(seed.name())) {
                continue;
            }
            int photoIndex = index;
            transactions.executeWithoutResult(status -> createHotel(seed, owners.get(seed.ownerIndex()), photoIndex));
        }
    }

    private void createHotel(HotelSeed seed, User owner, int index) {
        Hotel hotel = new Hotel();
        hotel.setName(seed.name());
        hotel.setCity(seed.city());
        hotel.setActive(true);
        hotel.setOwner(owner);
        hotel.setAmenities(seed.amenities());
        String cover = seed.coverPhoto() == null
                ? HOTEL_IMAGES.get(index % HOTEL_IMAGES.size())
                : "/assets/stays/" + seed.coverPhoto() + ".jpg";
        hotel.setPhotos(new String[]{cover, ROOM_IMAGES.get(index % ROOM_IMAGES.size())});
        hotel.setContactInfo(contactInfo(seed, index));
        hotel = hotelRepository.save(hotel);

        createRoom(hotel, seed.roomType(), seed.basePrice(), seed.capacity(), 8 + index % 8, index);
        if (seed.neighborhood() != null) {
            String upgradedRoom = seed.basePrice() >= 6000 ? "One-Bedroom Suite" : "Family Studio";
            createRoom(hotel, upgradedRoom, seed.basePrice() + 1650, 4, 5, index + 1);
        }
    }

    private void createRoom(Hotel hotel, String type, int price, int capacity, int count, int imageIndex) {
        Room room = new Room();
        room.setHotel(hotel);
        room.setType(type);
        room.setBasePrice(BigDecimal.valueOf(price));
        room.setTotalCount(count);
        room.setCapacity(capacity);
        room.setAmenities(capacity > 3
                ? new String[]{"Separate seating area", "Extra beds", "Private bathroom"}
                : new String[]{"Private bathroom", "Daily housekeeping", "Work desk"});
        room.setPhotos(new String[]{ROOM_IMAGES.get(imageIndex % ROOM_IMAGES.size())});
        inventoryService.initializeRoomForAYear(roomRepository.save(room));
    }

    private List<User> ownerProfiles() {
        List<OwnerSeed> ownerSeeds = List.of(
                new OwnerSeed("Aarav Mehta", "aarav.mehta@bookhaven.demo", Gender.MALE, LocalDate.of(1988, 4, 12)),
                new OwnerSeed("Priya Nair", "priya.nair@bookhaven.demo", Gender.FEMALE, LocalDate.of(1990, 8, 23)),
                new OwnerSeed("Rohan Banerjee", "rohan.banerjee@bookhaven.demo", Gender.MALE, LocalDate.of(1985, 1, 17)),
                new OwnerSeed("Kavya Reddy", "kavya.reddy@bookhaven.demo", Gender.FEMALE, LocalDate.of(1992, 11, 5)),
                new OwnerSeed("Vikram Singh", "vikram.singh@bookhaven.demo", Gender.MALE, LocalDate.of(1987, 6, 9)),
                new OwnerSeed("Neha Kapoor", "neha.kapoor@bookhaven.demo", Gender.FEMALE, LocalDate.of(1991, 3, 28)),
                new OwnerSeed("Arjun Das", "arjun.das@bookhaven.demo", Gender.MALE, LocalDate.of(1989, 9, 14)),
                new OwnerSeed("Meera Iyer", "meera.iyer@bookhaven.demo", Gender.FEMALE, LocalDate.of(1993, 2, 20)),
                new OwnerSeed("Kabir Sharma", "kabir.sharma@bookhaven.demo", Gender.MALE, LocalDate.of(1986, 12, 2)),
                new OwnerSeed("Ananya Joshi", "ananya.joshi@bookhaven.demo", Gender.FEMALE, LocalDate.of(1994, 7, 16))
        );
        return ownerSeeds.stream().map(seed -> userRepository.findByEmail(seed.email())
                .orElseGet(() -> createOwner(seed))).toList();
    }

    private User createOwner(OwnerSeed seed) {
        User owner = new User();
        owner.setName(seed.name());
        owner.setEmail(seed.email());
        owner.setPassword(passwordEncoder.encode(ownerPassword));
        owner.setGender(seed.gender());
        owner.setDateOfBirth(seed.dateOfBirth());
        owner.setRoles(Set.of(Role.HOTEL_OWNER));
        return userRepository.save(owner);
    }

    private void createGuestProfiles() {
        List<OwnerSeed> guestSeeds = List.of(
                new OwnerSeed("Ishita Verma", "ishita.verma@bookhaven.demo", Gender.FEMALE, LocalDate.of(1998, 5, 8)),
                new OwnerSeed("Rahul Khanna", "rahul.khanna@bookhaven.demo", Gender.MALE, LocalDate.of(1996, 10, 19)),
                new OwnerSeed("Sana Ali", "sana.ali@bookhaven.demo", Gender.FEMALE, LocalDate.of(1999, 1, 30)),
                new OwnerSeed("Dev Patel", "dev.patel@bookhaven.demo", Gender.MALE, LocalDate.of(1997, 7, 11))
        );
        for (OwnerSeed seed : guestSeeds) {
            if (userRepository.findByEmail(seed.email()).isPresent()) {
                continue;
            }
            User guest = new User();
            guest.setName(seed.name());
            guest.setEmail(seed.email());
            guest.setPassword(passwordEncoder.encode(guestPassword));
            guest.setGender(seed.gender());
            guest.setDateOfBirth(seed.dateOfBirth());
            guest.setRoles(Set.of(Role.GUEST));
            userRepository.save(guest);
        }
    }

    private HotelContactInfo contactInfo(HotelSeed seed, int index) {
        HotelContactInfo contactInfo = new HotelContactInfo();
        String neighborhood = seed.neighborhood() == null ? "" : seed.neighborhood() + ", ";
        contactInfo.setAddress(neighborhood + seed.city() + ", " + seed.region() + ", India");
        contactInfo.setLocation(seed.city());
        contactInfo.setEmail("reservations" + (index + 1) + "@bookhaven.demo");
        contactInfo.setPhoneNumber("+91 90000 " + String.format("%05d", index + 1));
        return contactInfo;
    }

    private record OwnerSeed(String name, String email, Gender gender, LocalDate dateOfBirth) {
    }

    private record HotelSeed(String name, String city, String region, String neighborhood, String roomType,
                             int basePrice, int capacity, int ownerIndex, String coverPhoto) {

        HotelSeed(String name, String city, String region, String roomType, int basePrice, int capacity, int ownerIndex) {
            this(name, city, region, null, roomType, basePrice, capacity, ownerIndex, null);
        }

        HotelSeed(String name, String city, String region, String neighborhood, String roomType,
                  int basePrice, int capacity, int ownerIndex) {
            this(name, city, region, neighborhood, roomType, basePrice, capacity, ownerIndex, null);
        }

        String[] amenities() {
            if (neighborhood == null) return new String[]{"Free Wi-Fi", "Breakfast", "Air conditioning", "24-hour front desk"};
            if (basePrice >= 6000) return new String[]{"Free Wi-Fi", "On-site restaurant", "Room service", "Concierge"};
            if (basePrice < 3000) return new String[]{"Free Wi-Fi", "Luggage storage", "Daily housekeeping"};
            return new String[]{"Free Wi-Fi", "Breakfast available", "Laundry service", "Family rooms"};
        }
    }

    private static final List<HotelSeed> HOTEL_SEEDS = List.of(
            new HotelSeed("Bay Vista Retreat", "Visakhapatnam", "Andhra Pradesh", "Ocean View Deluxe", 4200, 3, 0),
            new HotelSeed("Himalayan Orchid Lodge", "Itanagar", "Arunachal Pradesh", "Mountain King Room", 3900, 2, 1),
            new HotelSeed("Brahmaputra Riverside Stay", "Guwahati", "Assam", "Riverside Premium", 3600, 3, 2),
            new HotelSeed("Patliputra Heritage Inn", "Patna", "Bihar", "Heritage Double", 3000, 2, 3),
            new HotelSeed("Central Grove Hotel", "Raipur", "Chhattisgarh", "Executive Queen", 3300, 2, 4),
            new HotelSeed("Konkan Palm Resort", "Panaji", "Goa", "Garden Suite", 6200, 3, 5),
            new HotelSeed("Sabarmati Grand", "Ahmedabad", "Gujarat", "Business King", 4100, 2, 6),
            new HotelSeed("Millennium Residency", "Gurugram", "Haryana", "City View Deluxe", 5200, 2, 7),
            new HotelSeed("Cedar Peak Hotel", "Shimla", "Himachal Pradesh", "Valley View Room", 4800, 3, 8),
            new HotelSeed("Ranchi Forest Suites", "Ranchi", "Jharkhand", "Comfort Twin", 3400, 2, 9),
            new HotelSeed("Garden City Haven", "Bengaluru", "Karnataka", "Studio King", 5100, 2, 0),
            new HotelSeed("Malabar Harbour House", "Kochi", "Kerala", "Harbour View Suite", 5700, 3, 1),
            new HotelSeed("Lakeside Bhopal Retreat", "Bhopal", "Madhya Pradesh", "Lake View Double", 3500, 2, 2),
            new HotelSeed("Marine Drive Residency", "Mumbai", "Maharashtra", "Premier Sea View", 7800, 2, 3),
            new HotelSeed("Loktak Shore Hotel", "Imphal", "Manipur", "Scenic Deluxe", 3800, 3, 4),
            new HotelSeed("Cloudline Shillong Inn", "Shillong", "Meghalaya", "Pine View Room", 4300, 2, 5),
            new HotelSeed("Aizawl Hilltop Stay", "Aizawl", "Mizoram", "Hill View Queen", 3700, 2, 6),
            new HotelSeed("Naga Heritage Lodge", "Kohima", "Nagaland", "Traditional Deluxe", 3900, 3, 7),
            new HotelSeed("Temple City Suites", "Bhubaneswar", "Odisha", "Temple View King", 4000, 2, 8),
            new HotelSeed("Golden Gate Amritsar", "Amritsar", "Punjab", "Family Suite", 4600, 4, 9),
            new HotelSeed("Pink City Courtyard", "Jaipur", "Rajasthan", "Royal Double", 4900, 2, 0),
            new HotelSeed("Kanchenjunga Vista", "Gangtok", "Sikkim", "Peak View Suite", 5400, 3, 1),
            new HotelSeed("Coromandel Bay Hotel", "Chennai", "Tamil Nadu", "Coastal Executive", 4500, 2, 2),
            new HotelSeed("Deccan Heights Hotel", "Hyderabad", "Telangana", "Club King", 4700, 2, 3),
            new HotelSeed("Ujjayanta Palace Stay", "Agartala", "Tripura", "Heritage Queen", 3200, 2, 4),
            new HotelSeed("Gomti Riverfront Hotel", "Lucknow", "Uttar Pradesh", "Classic Deluxe", 3900, 3, 5),
            new HotelSeed("Doon Valley Retreat", "Dehradun", "Uttarakhand", "Valley Suite", 4400, 3, 6),
            new HotelSeed("Hooghly Heritage Hotel", "Kolkata", "West Bengal", "Colonial King", 4300, 2, 7),
            new HotelSeed("Capital Horizon Hotel", "New Delhi", "Delhi", "Metropolitan Suite", 6900, 2, 8),
            new HotelSeed("Waltair Veranda", "Visakhapatnam", "Andhra Pradesh", "Waltair Uplands", "Coastal Twin", 2650, 3, 1),
            new HotelSeed("Pine Terrace Inn", "Itanagar", "Arunachal Pradesh", "Naharlagun Road", "Hillview Queen", 2900, 2, 2),
            new HotelSeed("Uzan Bazaar House", "Guwahati", "Assam", "Uzan Bazaar", "Courtyard Double", 3150, 2, 3),
            new HotelSeed("Boring Road Residency", "Patna", "Bihar", "Boring Road", "Business Twin", 2350, 2, 4),
            new HotelSeed("Telibandha Lake Inn", "Raipur", "Chhattisgarh", "Telibandha", "Lakeside Queen", 2850, 2, 5),
            new HotelSeed("Fontainhas Veranda", "Panaji", "Goa", "Fontainhas", "Balcony Double", 3850, 2, 6),
            new HotelSeed("Ellisbridge Business Inn", "Ahmedabad", "Gujarat", "Ellisbridge", "Business Queen", 2850, 2, 7),
            new HotelSeed("Golf Course Road Studios", "Gurugram", "Haryana", "Golf Course Road", "Kitchenette Studio", 4450, 3, 8),
            new HotelSeed("Summer Hill Guesthouse", "Shimla", "Himachal Pradesh", "Summer Hill", "Heated Attic Twin", 3350, 2, 9),
            new HotelSeed("Morabadi Garden Inn", "Ranchi", "Jharkhand", "Morabadi", "Garden Double", 2400, 2, 0),
            new HotelSeed("Cubbon Courtyard Hotel", "Bengaluru", "Karnataka", "Richmond Town", "Courtyard Queen", 3950, 2, 1),
            new HotelSeed("Fort Kochi Pepper House", "Kochi", "Kerala", "Fort Kochi", "Veranda Double", 3700, 2, 2),
            new HotelSeed("Shyamla Hills Residence", "Bhopal", "Madhya Pradesh", "Shyamla Hills", "Lake Terrace Twin", 2900, 2, 3),
            new HotelSeed("Dadar Station Rooms", "Mumbai", "Maharashtra", "Dadar West", "Compact Twin", 3250, 2, 4),
            new HotelSeed("Kangla Gate Inn", "Imphal", "Manipur", "Kangla Road", "City Double", 2450, 2, 5),
            new HotelSeed("Laitumkhrah Pine House", "Shillong", "Meghalaya", "Laitumkhrah", "Heated Pinewood Twin", 3450, 2, 6),
            new HotelSeed("Chaltlang View Lodge", "Aizawl", "Mizoram", "Chaltlang", "Ridge View Double", 2800, 2, 7),
            new HotelSeed("Upper Chandmari Guesthouse", "Kohima", "Nagaland", "Upper Chandmari", "Hill View Twin", 2650, 2, 8),
            new HotelSeed("Kalinga Garden Residency", "Bhubaneswar", "Odisha", "Jayadev Vihar", "Garden Queen", 2850, 2, 9),
            new HotelSeed("Lawrence Road House", "Amritsar", "Punjab", "Lawrence Road", "Courtyard Twin", 2900, 2, 0),
            new HotelSeed("Bani Park Haveli", "Jaipur", "Rajasthan", "Bani Park", "Heritage Double", 3350, 2, 1),
            new HotelSeed("Ridge Walk Lodge", "Gangtok", "Sikkim", "Development Area", "Heated Ridge Twin", 3600, 2, 2),
            new HotelSeed("Mylapore Courtyard Stay", "Chennai", "Tamil Nadu", "Mylapore", "Courtyard Twin", 3250, 2, 3),
            new HotelSeed("Begumpet City Rooms", "Hyderabad", "Telangana", "Begumpet", "Executive Twin", 2950, 2, 4),
            new HotelSeed("Kunjaban Courtyard Inn", "Agartala", "Tripura", "Kunjaban", "Garden Twin", 2350, 2, 5),
            new HotelSeed("Gomti Nagar Suites", "Lucknow", "Uttar Pradesh", "Gomti Nagar", "Business Studio", 3150, 2, 6),
            new HotelSeed("Rajpur Road Garden Stay", "Dehradun", "Uttarakhand", "Rajpur Road", "Garden Double", 2950, 2, 7),
            new HotelSeed("Ballygunge Veranda House", "Kolkata", "West Bengal", "Ballygunge", "Veranda Queen", 3450, 2, 8),
            new HotelSeed("Karol Bagh Metro Inn", "New Delhi", "Delhi", "Karol Bagh", "Compact Queen", 2250, 2, 9),
            new HotelSeed("Lodhi Courtyard House", "New Delhi", "Delhi", "Lodhi Colony", "Courtyard King", 5300, 2, 0),
            new HotelSeed("Aerocity Runway Suites", "New Delhi", "Delhi", "Aerocity", "Soundproof King", 8900, 2, 1),
            new HotelSeed("Colaba Harbour House", "Mumbai", "Maharashtra", "Colaba", "Harbour King", 9400, 2, 2),
            new HotelSeed("Whitefield Park Residence", "Bengaluru", "Karnataka", "Whitefield", "Kitchenette Twin", 2850, 2, 3),
            new HotelSeed("Elliot's Shore Boutique", "Chennai", "Tamil Nadu", "Besant Nagar", "Sea Breeze King", 6450, 2, 4),
            new HotelSeed("Gachibowli Workstay", "Hyderabad", "Telangana", "Gachibowli", "Business Studio", 5200, 2, 5),
            new HotelSeed("Miramar Sandstone Suites", "Panaji", "Goa", "Miramar", "Sea View Balcony", 8300, 2, 6),
            new HotelSeed("Civil Lines Palace Court", "Jaipur", "Rajasthan", "Civil Lines", "Heritage King", 7200, 2, 7),
            new HotelSeed("Marigold Court", "New Delhi", "Delhi", "Sundar Nagar", "Courtyard King", 4600, 2, 0, "marigold-room"),
            new HotelSeed("The Saffron Rooms", "New Delhi", "Delhi", "Nizamuddin East", "Saffron Queen", 3950, 2, 1, "saffron-room"),
            new HotelSeed("Indigo Terrace", "Mumbai", "Maharashtra", "Lower Parel", "Skyline King", 7800, 2, 3, "indigo-terrace"),
            new HotelSeed("Monsoon Veranda", "Bengaluru", "Karnataka", "Indiranagar", "Veranda Studio", 4100, 2, 5, "monsoon-veranda"),
            new HotelSeed("Coral Palm Retreat", "Panaji", "Goa", "Dona Paula", "Palm View King", 6500, 2, 6, "coral-palm"),
            new HotelSeed("Cobalt Coast House", "Panaji", "Goa", "Miramar", "Ocean Terrace Suite", 8500, 3, 2, "cobalt-coast"),
            new HotelSeed("Lantern Quay", "Kochi", "Kerala", "Mattancherry", "Waterside Double", 5200, 2, 4, "lantern-quay"),
            new HotelSeed("Bayleaf Courtyard", "Chennai", "Tamil Nadu", "Neelankarai", "Courtyard Double", 5700, 2, 7, "bayleaf-courtyard")
    );
}
