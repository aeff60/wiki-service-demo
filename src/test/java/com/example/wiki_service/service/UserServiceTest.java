package com.example.wiki_service.service;

import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UserServiceTest {

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService();
    }

    @Test
    void getUserInfo_shouldContainUserName() {
        String result = userService.getUserInfo("alice");
        assertTrue(result.contains("alice"));
    }

    @Test
    void registerUser_shouldContainUsername() {
        String result = userService.registerUser("bob", "secret");
        assertTrue(result.contains("bob"));
    }
}
