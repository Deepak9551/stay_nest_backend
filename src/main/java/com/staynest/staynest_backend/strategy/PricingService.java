package com.staynest.staynest_backend.strategy;

import com.staynest.staynest_backend.entity.Inventory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class PricingService {

    public BigDecimal calculate_dynamic_pricing(Inventory inventory){

        PricingStrategy pricing_strategy = new BasePriceStrategy();

        // Pricing Strategies
        pricing_strategy = new SurgePricingStrategy(pricing_strategy);
        pricing_strategy = new OccupancyPriceStrategy(pricing_strategy);
        pricing_strategy = new UrgencyPriceStrategy(pricing_strategy);
        pricing_strategy = new HolidayPriceStrategy(pricing_strategy);

        return pricing_strategy.calculate_price(inventory);

    }

    // return the sum of the inventories price
    public BigDecimal calculate_total_price(List<Inventory> inventoryList){
      return  inventoryList.stream()
                .map(this::calculate_dynamic_pricing)
                .reduce(BigDecimal.ZERO,BigDecimal::add);
    }

}
