package com.example.bankcards.service;

import com.example.bankcards.dto.UserCreateDTO;
import com.example.bankcards.dto.UserDTO;
import com.example.bankcards.dto.UserUpdateDTO;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.InvalidPasswordException;
import com.example.bankcards.exception.UserNotFoundException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.security.JwtUtil;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.nio.file.AccessDeniedException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {
    private final ConverterToDTOService converterToDTOService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final CardRepository cardRepository;
    private final JwtUtil jwtUtil;

    public List<UserDTO> findAllUser(Pageable pageable){
        List<UserDTO> userDTOList = new ArrayList<>();
        userRepository.findAll(pageable)
                .forEach(user -> userDTOList.add(converterToDTOService.userConverter(user)));
        return userDTOList;
    }

    public UserDTO findUserById(UUID id){
        var user = userRepository.findById(id).orElseThrow(() -> new UserNotFoundException("Пользователь с таким ид не найден"));
        return converterToDTOService.userConverter(user);
    }

    public String loginUser(String login, String password){
        var user = userRepository.findByLogin(login).orElseThrow(() -> new UserNotFoundException("Пользователь с таким логином не найден"));
        if(passwordEncoder.matches(password, user.getPassword())){
            return jwtUtil.generateToken(user.getId(), user.getUserType());
        }
        else
            throw new InvalidPasswordException("Пароли не совпадают");
    }

    public UserDTO createUser(UserCreateDTO userCreateDTO){
        User user = new User();
        user.setLogin(userCreateDTO.getLogin());
        user.setPassword(passwordEncoder.encode(userCreateDTO.getPassword()));
        user.setUserType(userCreateDTO.getUserType());
        user = userRepository.save(user);
        return converterToDTOService.userConverter(user);
    }

    public UserDTO updateUser(UserUpdateDTO userUpdateDTO){
        User user = userRepository.findById(userUpdateDTO.getId()).orElseThrow(()-> new UserNotFoundException("Пользователь с таким ид не найден"));
        user.setUserType(userUpdateDTO.getUserType());
        if(userUpdateDTO.getPassword() != null)
            user.setPassword(passwordEncoder.encode(userUpdateDTO.getPassword()));
        user = userRepository.save(user);
        return converterToDTOService.userConverter(user);
    }

    @Transactional
    public void deleteUserById(UUID id){
        cardRepository.deleteAllByUserID(id);
        userRepository.deleteById(id);
    }
}
