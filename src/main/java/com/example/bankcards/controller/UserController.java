package com.example.bankcards.controller;

import com.example.bankcards.dto.UserCreateDTO;
import com.example.bankcards.dto.UserLoginDTO;
import com.example.bankcards.dto.UserUpdateDTO;
import com.example.bankcards.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/user")
@Tag(name = "User Controller", description = "Operations with user")
public class UserController {
    private final UserService userService;

    @GetMapping("/admin")
    @Operation(summary = "Поиск всех пользователей (только для ADMIN)")
    public ResponseEntity<?> getAllUser(
            @Parameter(description = "Параметры пагинации") Pageable pageable){
        var users = userService.findAllUser(pageable);
        return ResponseEntity.status(HttpStatus.OK).body(users);
    }

    @GetMapping("/admin/id/{userId}")
    @Operation(summary = "Поиск пользователя по ИД (только для ADMIN)")
    public ResponseEntity<?> getUserById(
            @Parameter(description = "Ид пользователя") @PathVariable(name = "userId")UUID id){
        var user = userService.findUserById(id);
        return ResponseEntity.status(HttpStatus.OK).body(user);
    }

    @PostMapping("/login")
    @Operation(summary = "Логин пользователя")
    public ResponseEntity<?> login(
             @RequestBody @Valid UserLoginDTO userLoginDTO){
        var token = userService.loginUser(userLoginDTO.getLogin(), userLoginDTO.getPassword());
        return ResponseEntity.status(HttpStatus.OK).body(token);
    }

    @PostMapping
    @Operation(summary = "Регистрация пользователя")
    public ResponseEntity<?> createUser(@RequestBody @Valid UserCreateDTO userCreateDTO){
        var user = userService.createUser(userCreateDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(user);
    }

    @PutMapping("/admin")
    @Operation(summary = "Изменить пользователя (только для ADMIN)")
    public ResponseEntity<?> updateUser(@RequestBody @Valid UserUpdateDTO userUpdateDTO){
        var user = userService.updateUser(userUpdateDTO);
        return ResponseEntity.status(HttpStatus.OK).body(user);
    }

    @DeleteMapping("/admin/delete/{userId}")
    @Operation(summary = "Удаление пользователя (только для ADMIN)")
    public ResponseEntity<?> deleteUser(
            @Parameter(description = "Ид пользователя") @PathVariable(name = "userId")UUID id){
        userService.deleteUserById(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).body("Удаление успешно");
    }
}
