package com.staynest.staynest_backend.controller.admin;

import com.staynest.staynest_backend.dto.InventoryDto;
import com.staynest.staynest_backend.dto.UpdateInventoryRequestDto;
import com.staynest.staynest_backend.services.InventoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin/inventory")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryService inventoryService;

    @GetMapping("/rooms/{roomId}")
    public ResponseEntity<List<InventoryDto>> getAllInventoryByRoom(@PathVariable Long roomId){

        return ResponseEntity.ok(inventoryService.get_all_inventory_by_room(roomId));
    }

    @PatchMapping("/rooms/{roomId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseEntity<List<InventoryDto>> updateInventory(@PathVariable Long roomId, @RequestBody UpdateInventoryRequestDto updateInventoryRequestDto){

       inventoryService.update_inventory(roomId,updateInventoryRequestDto);
       return ResponseEntity.noContent().build();
    }
}
