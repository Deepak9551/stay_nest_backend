package com.staynest.staynest_backend.services;

import com.staynest.staynest_backend.dto.UpdateProfileRequestDto;
import com.staynest.staynest_backend.dto.UserDto;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

public interface UserService {
    UserDetails loadUserByUsername(String email) throws UsernameNotFoundException;

    void update_user_profile(Long userId, UpdateProfileRequestDto updateProfileRequestDto);

    UserDto fetch_user_profile(Long userId);
}
