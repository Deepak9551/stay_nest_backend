package com.staynest.staynest_backend.dto;

import lombok.Builder;

import java.math.BigDecimal;


public record HotelReportDto
        (
                Long confirmedBookedCount,
                BigDecimal totalRevenue,
                BigDecimal totalAvgRevenue
         ){
}
