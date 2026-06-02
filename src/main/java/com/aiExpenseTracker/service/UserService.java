package com.aiExpenseTracker.service;

import com.aiExpenseTracker.security.UserPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    public Long getAuthenticatedUserId() {
        UserPrincipal principal = (UserPrincipal) SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal();
        return Long.parseLong(principal.getId());
    }
}
