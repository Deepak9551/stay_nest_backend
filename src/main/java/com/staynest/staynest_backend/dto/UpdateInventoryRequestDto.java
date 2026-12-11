package com.staynest.staynest_backend.dto;


import java.math.BigDecimal;
import java.time.LocalDate;


public record UpdateInventoryRequestDto(



        BigDecimal surgeFactor,


        Boolean closed,

        LocalDate startDate,

        LocalDate endDate
) {
}
