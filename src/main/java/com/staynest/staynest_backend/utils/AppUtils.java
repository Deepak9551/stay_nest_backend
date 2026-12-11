package com.staynest.staynest_backend.utils;

import com.staynest.staynest_backend.entity.User;
import org.springframework.security.core.context.SecurityContextHolder;

public class AppUtils {

    public static User get_current_user(){
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }
}
