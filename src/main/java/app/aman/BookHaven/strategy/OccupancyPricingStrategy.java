package app.aman.BookHaven.strategy;


import app.aman.BookHaven.entity.Inventory;
import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;

@RequiredArgsConstructor
public class OccupancyPricingStrategy implements PricingStrategy{

    private final PricingStrategy wrapped;

    @Override
    public BigDecimal calculatePrice(Inventory inventory) {
        BigDecimal price = wrapped.calculatePrice(inventory);
        if (inventory.getTotalCount() == null || inventory.getTotalCount() <= 0) {
            return price;
        }
        double occupancyRate = (double) inventory.getBookedCount() / inventory.getTotalCount();
        if (occupancyRate > 0.8) {
            price = price.multiply(BigDecimal.valueOf(1.8));
        } else if (occupancyRate > 0.6) {
            price = price.multiply(BigDecimal.valueOf(1.4));
        } else if (occupancyRate > 0.4) {
            price = price.multiply(BigDecimal.valueOf(1.2));
        }
        return price;
    }
}
