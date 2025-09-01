package com.example.bankcards.service;

import com.example.bankcards.dto.UserCreateDTO;
import com.example.bankcards.dto.UserDTO;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.InvalidPasswordException;
import com.example.bankcards.exception.UserNotFoundException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.security.JwtUtil;
import com.example.bankcards.util.UserType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private CardRepository cardRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private ConverterToDTOService converterToDTOService;

    @InjectMocks
    private UserService userService;

    @Test
    void findAllUserTest() {
        Pageable pageable = PageRequest.of(0, 3);
        User user = new User();

        UserDTO userDTO = new UserDTO();

        when(userRepository.findAll(pageable)).thenReturn(List.of(user));
        when(converterToDTOService.userConverter(user)).thenReturn(userDTO);

        List<UserDTO> result = userService.findAllUser(pageable);

        assertThat(result).hasSize(1);
        verify(userRepository).findAll(pageable);
    }

    @Test
    void findUserByIdTest() {
        UUID userId = UUID.randomUUID();
        User user = new User();
        UserDTO userDTO = new UserDTO();

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(converterToDTOService.userConverter(user)).thenReturn(userDTO);

        UserDTO result = userService.findUserById(userId);

        assertThat(result).isEqualTo(userDTO);
    }

    @Test
    void findUserByIdTestWithException() {
        UUID userId = UUID.randomUUID();
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.findUserById(userId));
    }

    @Test
    void loginUserTest() {
        String login = "test";
        String password = "password";
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setUserType(UserType.USER);
        user.setPassword("encodedPassword");

        when(userRepository.findByLogin(login)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(password, user.getPassword())).thenReturn(true);
        when(jwtUtil.generateToken(user.getId(), user.getUserType())).thenReturn("token");

        String result = userService.loginUser(login, password);

        assertThat(result).isEqualTo("token");
    }

    @Test
    void loginUserTestWithException() {
        String login = "test";
        String password = "wrong";
        User user = new User();
        user.setPassword("encodedPassword");

        when(userRepository.findByLogin(login)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(password, user.getPassword())).thenReturn(false);

        assertThrows(InvalidPasswordException.class, () -> userService.loginUser(login, password));
    }

    @Test
    void createUserTest() {

        UserCreateDTO dto = new UserCreateDTO();
        dto.setLogin("test");
        dto.setPassword("password");
        dto.setUserType(UserType.USER);

        User savedUser = new User();
        UserDTO expectedDTO = new UserDTO();

        when(passwordEncoder.encode("password")).thenReturn("encoded");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);
        when(converterToDTOService.userConverter(savedUser)).thenReturn(expectedDTO);

        UserDTO result = userService.createUser(dto);

        assertThat(result).isEqualTo(expectedDTO);
        verify(userRepository).save(any(User.class));
    }

    @Test
    void deleteUserByIdTest() {

        UUID userId = UUID.randomUUID();
        doNothing().when(cardRepository).deleteAllByUserID(userId);
        doNothing().when(userRepository).deleteById(userId);

        userService.deleteUserById(userId);

        verify(cardRepository).deleteAllByUserID(userId);
        verify(userRepository).deleteById(userId);
    }
}