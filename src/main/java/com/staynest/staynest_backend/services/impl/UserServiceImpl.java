package com.staynest.staynest_backend.services.impl;

import com.staynest.staynest_backend.dto.UpdateProfileRequestDto;
import com.staynest.staynest_backend.dto.UserDto;
import com.staynest.staynest_backend.entity.User;
import com.staynest.staynest_backend.exception.ResourceNotFound;
import com.staynest.staynest_backend.mapper.UserMapper;
import com.staynest.staynest_backend.repository.UserRepository;
import com.staynest.staynest_backend.services.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.staynest.staynest_backend.advice.ErrorCode.*;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserDetailsService , UserService {

    private final UserRepository userRepository;

    private final UserMapper userMapper;
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFound("user", "email", EMAIL_NOT_FOUND));

        return user;
    }

    @Override
    @Transactional
    public void update_user_profile(Long userId, UpdateProfileRequestDto updateProfileRequestDto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFound("user", "user_id", USER_NOT_FOUND));
        userMapper.update_user(updateProfileRequestDto,user);
        // auto update because it is dirty
    }

    @Override
    public UserDto fetch_user_profile(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFound("user", "user_id", USER_NOT_FOUND));

        return userMapper.toDto(user);
    }

}
