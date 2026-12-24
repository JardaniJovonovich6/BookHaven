package app.aman.BookHaven.repository;

import app.aman.BookHaven.dto.HotelPriceDto;
import app.aman.BookHaven.entity.Hotel;
import app.aman.BookHaven.entity.HotelMinPrice;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface HotelMinPriceRepository extends JpaRepository<HotelMinPrice , Long> {
    @Query("""
            SELECT new app.aman.BookHaven.dto.HotelPriceDto(i.hotel, AVG(i.price))
            FROM HotelMinPrice i
            WHERE i.hotel.city = :city
                AND i.date >= :startDate AND i.date < :endDate
                AND i.hotel.active = true
                AND EXISTS (
                    SELECT inventory.room.id
                    FROM Inventory inventory
                    WHERE inventory.hotel = i.hotel
                        AND inventory.date >= :startDate AND inventory.date < :endDate
                        AND inventory.closed = false
                        AND (inventory.totalCount - inventory.bookedCount - inventory.reservedCount) >= :roomsCount
                    GROUP BY inventory.room.id
                    HAVING COUNT(inventory.id) = :dateCount
                )
           GROUP BY i.hotel
           HAVING COUNT(i.id) = :dateCount
           """)
    Page<HotelPriceDto> findHotelsWithAvailableInventory(
            @Param("city") String city,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("roomsCount") Integer roomsCount,
            @Param("dateCount") Long dateCount,
            Pageable pageable
    );

    Optional<HotelMinPrice> findByHotelAndDate(Hotel hotel, LocalDate date);

    List<HotelMinPrice> findByHotelAndDateBetween(Hotel hotel, LocalDate startDate, LocalDate endDate);
}
