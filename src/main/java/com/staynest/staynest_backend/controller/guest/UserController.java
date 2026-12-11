package com.staynest.staynest_backend.controller.guest;

import com.staynest.staynest_backend.dto.BookingDto;
import com.staynest.staynest_backend.dto.UpdateProfileRequestDto;
import com.staynest.staynest_backend.dto.UserDto;
import com.staynest.staynest_backend.entity.User;
import com.staynest.staynest_backend.services.BookingService;
import com.staynest.staynest_backend.services.UserService;
import com.staynest.staynest_backend.utils.AppUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    public final UserService userService;
    public final BookingService bookingService;

    // update user profile
    @PostMapping("/{id}")
    public ResponseEntity<Void> update_profile(@PathVariable Long id, @RequestBody UpdateProfileRequestDto updateProfileRequestDto){
       userService.update_user_profile(id,updateProfileRequestDto);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/mybooking")
    public ResponseEntity<List<BookingDto>> get_all_user_booking(){

        return ResponseEntity.ok(bookingService.get_all_user_booking());
    }


    @GetMapping("/profile")
    public ResponseEntity<UserDto> fetch_user_profile(){
        User currentUser = AppUtils.get_current_user();
        return ResponseEntity.ok(userService.fetch_user_profile(currentUser.getId()));
    }
}
