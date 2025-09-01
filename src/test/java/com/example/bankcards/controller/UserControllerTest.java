package com.example.bankcards.controller;

import com.example.bankcards.dto.UserDTO;
import com.example.bankcards.security.JwtFilter;
import com.example.bankcards.service.UserService;
import com.example.bankcards.util.UserType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.MediaType;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.is;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@WebMvcTest(
        controllers = UserController.class,
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE,
                classes = JwtFilter.class
        ),
        excludeAutoConfiguration = SecurityAutoConfiguration.class
)
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @Test
    void getUserById_shouldReturnUser() throws Exception {
        UUID id = UUID.randomUUID();
        UserDTO userDTO = new UserDTO();
        userDTO.setId(id);
        userDTO.setUserType(UserType.USER);

        Mockito.when(userService.findUserById(eq(id))).thenReturn(userDTO);

        mockMvc.perform(get("/api/v1/user/admin/id/{userId}", id))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id", is(id.toString())))
                .andExpect(jsonPath("$.userType", is("USER")));

        verify(userService).findUserById(eq(id));
    }

    @Test
    void login_shouldReturnToken() throws Exception {
        String loginJson = """
                {"login":"user1","password":"pass123"}
                """;
        String token = "jwt-token";
        Mockito.when(userService.loginUser(anyString(), anyString())).thenReturn(token);

        mockMvc.perform(post("/api/v1/user/login")
                        .contentType(String.valueOf(MediaType.APPLICATION_JSON))
                        .content(loginJson))
                .andDo(print())
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("jwt-token")));

        verify(userService).loginUser(eq("user1"), eq("pass123"));
    }

    @Test
    void createUser_shouldReturnCreatedUser() throws Exception {
        String createJson = """
                {"login":"newuser","password":"pass123","userType":"USER"}
                """;
        UserDTO userDTO = new UserDTO();
        userDTO.setId(UUID.randomUUID());
        userDTO.setUserType(UserType.USER);

        Mockito.when(userService.createUser(any())).thenReturn(userDTO);

        mockMvc.perform(post("/api/v1/user")
                        .contentType(String.valueOf(MediaType.APPLICATION_JSON))
                        .content(createJson))
                .andDo(print())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userType", is("USER")));

        verify(userService).createUser(any());
    }
}
