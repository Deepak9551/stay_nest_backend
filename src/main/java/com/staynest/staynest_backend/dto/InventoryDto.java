
package com.staynest.staynest_backend.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record InventoryDto(

        Long id,

        LocalDate date,

        Integer bookedCount,

        Integer reversedCount,

        Integer totalCount,

        BigDecimal surgeFactor,

        BigDecimal price,

        String city,

        Boolean closed,

        LocalDateTime createdAt,

        LocalDateTime updatedAt

) {}
