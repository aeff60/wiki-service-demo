package com.example.wiki_service.controller;

import static org.hamcrest.Matchers.containsString;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import static org.mockito.Mockito.when; 
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post; 
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status; 
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
 
import com.example.wiki_service.service.UserService; 

@ExtendWith(MockitoExtension.class) 
class UserControllerTest { 

    @Mock 
    private UserService userService; 

    private MockMvc mockMvc; 

    @BeforeEach 
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(new UserController(userService))
                .build();
    }

    @Test
    void getUserInfo_shouldReturn200() throws Exception {
        when(userService.getUserInfo("alice"))
                .thenReturn("{\"user\": \"alice\"}");

        mockMvc.perform(get("/api/userInfo")
                        .header("X-User-Name", "alice"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("alice")));
    }

    @Test
    void registerUser_shouldReturn200() throws Exception {
        when(userService.registerUser("bob", "secret"))
                .thenReturn("{\"message\": \"User 'bob' registered successfully!\"}" );

        mockMvc.perform(post("/api/register")
                        .param("username", "bob")
                        .param("password", "secret"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("bob")));
    }
}
