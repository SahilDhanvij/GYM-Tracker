package com.gymtracker.controller;

import com.gymtracker.model.User;
import org.springframework.security.core.context.SecurityContextHolder;

public abstract class ApiControllerBase {

    protected User currentUser() {
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    protected Long currentUserId() {
        return currentUser().getId();
    }
}
