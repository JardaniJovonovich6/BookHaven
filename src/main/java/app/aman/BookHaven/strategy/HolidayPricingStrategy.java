package app.aman.BookHaven.strategy;


import app.aman.BookHaven.entity.Inventory;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.MonthDay;
import java.util.Set;

@RequiredArgsConstructor
public class HolidayPricingStrategy implements PricingStrategy{

    private static final BigDecimal NATIONAL_HOLIDAY_MULTIPLIER = new BigDecimal("1.25");
    private static final Set<MonthDay> NATIONAL_HOLIDAYS = Set.of(
            MonthDay.of(1, 26),
            MonthDay.of(8, 15),
            MonthDay.of(10, 2)
    );

    private final PricingStrategy wrapped;

    @Override
    public BigDecimal calculatePrice(Inventory inventory) {
        BigDecimal price = wrapped.calculatePrice(inventory);
        if (NATIONAL_HOLIDAYS.contains(MonthDay.from(inventory.getDate()))) {
            return price.multiply(NATIONAL_HOLIDAY_MULTIPLIER);
        }
        return price;
    }
}
