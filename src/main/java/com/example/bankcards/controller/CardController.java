package com.example.bankcards.controller;

import com.example.bankcards.dto.*;
import com.example.bankcards.service.CardService;
import com.example.bankcards.service.TransferService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/card")
@Tag(name = "Card Controller", description = "Operations with card")
public class CardController {
    private final CardService cardService;
    private final TransferService transferService;

    @Operation(summary = "Поиск всех карт (только для ADMIN)")
    @GetMapping("/admin")
    public ResponseEntity<?> findAllCard(
            @Parameter(description = "Параметры пагинации") Pageable pageable){
        var cardList = cardService.findAllCard(pageable);
        return ResponseEntity.status(HttpStatus.OK).body(cardList);
    }


    @GetMapping("/my")
    @Operation(summary = "Поиск всех своих карт")
    public ResponseEntity<?> findMyCard(
            @Parameter(description = "Параметры пагинации") Pageable pageable){
        var auth = SecurityContextHolder.getContext().getAuthentication();
        var cardList =cardService.findAllCardByUser(UUID.fromString(auth.getName()),pageable);
        return ResponseEntity.status(HttpStatus.OK).body(cardList);
    }

    @PostMapping("/block")
    @Operation(summary = "Запрос на блокировку карты")
    public ResponseEntity<?> blockMyCard(@RequestBody @Valid CardDTO cardDTO){
        cardService.blockCard(cardDTO);
        return ResponseEntity.status(HttpStatus.OK).body("Карта успешно заблокирована\n");
    }

    @GetMapping("/my/balance")
    @Operation(summary = "Получить общий баланс со всех карт")
    public ResponseEntity<?> getMyBalance(){
        var balance = cardService.getMyBalance();
        return ResponseEntity.status(HttpStatus.OK).body(balance);
    }

    @PostMapping("/admin")
    @Operation(summary = "Создать карту (только для ADMIN)")
    public ResponseEntity<?> createCard(@RequestBody @Valid CardCreateDTO createCardDTO){
        var cardDTO = cardService.createCard(createCardDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(cardDTO);
    }


    @PutMapping("/admin")
    @Operation(summary = "Изменить карту (только для ADMIN)")
    public ResponseEntity<?> updateCard(@RequestBody @Valid CardUpdateDTO cardUpdateDTO){
        var cardDTO = cardService.updateCard(cardUpdateDTO);
        return ResponseEntity.status(HttpStatus.OK).body(cardDTO);
    }

    @DeleteMapping("/admin/delete/{cardNumber}")
    @Operation(summary = "Удалить карту (только для ADMIN)")
    public ResponseEntity<?> deleteCard(
            @Parameter(description = "Номер карты") @PathVariable(name = "cardNumber") String number){
        cardService.deleteCardByNumber(number);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).body("Удаление успешно");
    }

    @PostMapping("/transfer")
    @Operation(summary = "Перевод денег с карты на карту")
    public ResponseEntity<?> transfer(@RequestBody TransferDTO transferDTO){
        transferService.transfer(transferDTO.getNumberFrom(), transferDTO.getNumberTo(), transferDTO.getAmount());
        return ResponseEntity.status(HttpStatus.OK).body("Перевод завершен");
    }

}
