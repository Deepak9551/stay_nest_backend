package com.staynest.staynest_backend.mapper;

import com.staynest.staynest_backend.dto.HotelDto;
import com.staynest.staynest_backend.entity.Hotel;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring")
public interface HotelMapper {

    HotelDto toDto(Hotel hotel);

    Hotel toEntity(HotelDto hotelDto);

    // Update existing entity ( handle patch update )
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id",ignore = true)
    void updateHotel(HotelDto dto, @MappingTarget Hotel hotel);

    List<HotelDto> toDtos(List<Hotel> hotels);
}
