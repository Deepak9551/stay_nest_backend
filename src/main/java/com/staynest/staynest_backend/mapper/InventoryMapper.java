package com.staynest.staynest_backend.mapper;

import com.staynest.staynest_backend.dto.InventoryDto;
import com.staynest.staynest_backend.entity.Inventory;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface InventoryMapper {

    InventoryDto toDto(Inventory inventory);

    Inventory toEntity(InventoryDto inventoryDto);

    List<Inventory> toEntities(List<Inventory> inventories);
    List<InventoryDto> toDtos(List<Inventory> inventoriesDto);

}
