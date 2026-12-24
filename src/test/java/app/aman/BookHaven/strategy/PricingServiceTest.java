package app.aman.BookHaven.strategy;

import app.aman.BookHaven.entity.Inventory;
import app.aman.BookHaven.entity.Room;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PricingServiceTest {

    private final PricingService pricingService = new PricingService();

    @Test
    void calculateDynamicPricing_forBookingWithinSevenDays_appliesUrgencyMultiplier() {
        Inventory inventory = inventory(LocalDate.now());

        BigDecimal price = pricingService.calculateDynamicPricing(inventory);

        assertEquals(0, new BigDecimal("115.00").compareTo(price));
    }

    @Test
    void totalPriceSumsDynamicPriceForEachNight() {
        Inventory firstNight = inventory(LocalDate.of(2027, 1, 25));
        Inventory secondNight = inventory(LocalDate.of(2027, 1, 25));

        BigDecimal total = pricingService.calculateTotalPrice(List.of(firstNight, secondNight));

        assertEquals(0, new BigDecimal("200.00").compareTo(total));
    }

    @Test
    void calculateDynamicPricing_whenOccupancyExceedsEightyPercent_appliesOccupancyMultiplier() {
        Inventory inventory = inventory(LocalDate.of(2027, 1, 25));
        inventory.setBookedCount(9);

        BigDecimal price = pricingService.calculateDynamicPricing(inventory);

        assertEquals(0, new BigDecimal("180.00").compareTo(price));
    }

    @Test
    void calculateDynamicPricing_whenInventoryHasNoRooms_keepsBasePrice() {
        Inventory inventory = inventory(LocalDate.of(2027, 1, 25));
        inventory.setTotalCount(0);

        BigDecimal price = pricingService.calculateDynamicPricing(inventory);

        assertEquals(0, new BigDecimal("100.00").compareTo(price));
    }

    @Test
    void calculateDynamicPricing_onNationalHoliday_appliesHolidayMultiplier() {
        Inventory inventory = inventory(LocalDate.of(2027, 1, 26));

        BigDecimal price = pricingService.calculateDynamicPricing(inventory);

        assertEquals(0, new BigDecimal("125.00").compareTo(price));
    }

    @Test
    void calculateDynamicPricing_onWeekend_appliesWeekendMultiplier() {
        Inventory inventory = inventory(LocalDate.of(2027, 1, 30));

        BigDecimal price = pricingService.calculateDynamicPricing(inventory);

        assertEquals(0, new BigDecimal("110.00").compareTo(price));
    }

    private Inventory inventory(LocalDate date) {
        Room room = new Room();
        room.setBasePrice(new BigDecimal("100.00"));
        return Inventory.builder()
                .room(room)
                .date(date)
                .reservedCount(0)
                .bookedCount(0)
                .totalCount(10)
                .surgeFactor(BigDecimal.ONE)
                .build();
    }
}
