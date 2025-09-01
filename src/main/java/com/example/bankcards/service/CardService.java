package com.example.bankcards.service;

import com.example.bankcards.dto.CardDTO;
import com.example.bankcards.dto.CardCreateDTO;
import com.example.bankcards.dto.CardUpdateDTO;
import com.example.bankcards.entity.Card;
import com.example.bankcards.exception.CardNotFoundException;
import com.example.bankcards.exception.CardOwnershipException;
import com.example.bankcards.exception.UserNotFoundException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.util.CardEncryptService;
import com.example.bankcards.util.CardNumberGenerate;
import com.example.bankcards.util.CardStatus;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import java.math.BigDecimal;
import java.nio.file.AccessDeniedException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CardService {
    private final ConverterToDTOService converterToDTOService;
    private final CardRepository cardRepository;
    private final UserRepository userRepository;
    private final CardEncryptService cardEncryptService;
    private final CardNumberGenerate cardNumberGenerate;


    public List<CardDTO> findAllCard(Pageable pageable){
        List<CardDTO> cardDTOList = new ArrayList<>();
        cardRepository.findAll(pageable)
                .forEach(card -> cardDTOList.add(converterToDTOService.cardConverter(card)));
        return cardDTOList;
    }

    public List<CardDTO> findAllCardByUser(UUID userId, Pageable pageable){
        List<CardDTO> cardDTOList = new ArrayList<>();
        cardRepository.findAllByUserID(userId, pageable)
                .forEach(card -> cardDTOList.add(converterToDTOService.cardConverter(card)));
        return cardDTOList;
    }

    public CardDTO findByNumber(String number){
        var card = cardRepository.findById(number).orElseThrow(() -> new CardNotFoundException("Карты с таким номером не существет"));
        return converterToDTOService.cardConverter(card);
    }

    public CardDTO createCard(CardCreateDTO cardDTO){
        try {
            Card card = new Card();
            card.setActiveBefore(cardDTO.getActiveBefore());
            card.setBalance(BigDecimal.ZERO);
            card.setCardStatus(CardStatus.ACTIVE);
            var user = userRepository.findById(cardDTO.getUserDTO().getId()).orElseThrow(() -> new UserNotFoundException("Пользователь с таким ид не найден"));
            card.setUser(user);
            var number = cardNumberGenerate.generate();
            card.setNumber(cardEncryptService.encrypt(number));
            card = cardRepository.save(card);
            return converterToDTOService.cardConverter(card);
        } catch (NoSuchPaddingException | InvalidKeyException | IllegalBlockSizeException | NoSuchAlgorithmException |
                 BadPaddingException e) {
            throw new RuntimeException(e);
        }
    }

    public CardDTO updateCard(CardUpdateDTO cardUpdateDTO){
        try {
            var cardNumber = cardEncryptService.encrypt(converterToDTOService.converterNumberCardFromDTOToEntity(cardUpdateDTO.getNumber()));
            var card = cardRepository.findById(cardNumber).orElseThrow(() -> new CardNotFoundException("Карта с таким номером не существует"));
            card.setCardStatus(cardUpdateDTO.getCardStatus());
            card.setActiveBefore(cardUpdateDTO.getActiveBefore());
            card.setBalance(cardUpdateDTO.getBalance());
            card = cardRepository.save(card);
            return converterToDTOService.cardConverter(card);
        } catch (NoSuchPaddingException | IllegalBlockSizeException | NoSuchAlgorithmException | BadPaddingException |
                 InvalidKeyException e) {
            throw new RuntimeException(e);
        }
    }

    public CardDTO blockCard(CardDTO cardDTO){
        try {
            var cardNumber = converterToDTOService.converterNumberCardFromDTOToEntity(cardDTO.getNumber());
            var card = cardRepository.findById(cardEncryptService.encrypt(cardNumber)).orElseThrow(() -> new CardNotFoundException("Карта с таким номером не существует"));
            var auth = SecurityContextHolder.getContext().getAuthentication();
            if(!card.getUser().getId().toString().equals(auth.getName()))
                throw new CardOwnershipException("Вы не являетесь владельцем этой карты");
            card.setCardStatus(CardStatus.BLOCKED);
            card = cardRepository.save(card);
            return converterToDTOService.cardConverter(card);
        } catch (NoSuchPaddingException | NoSuchAlgorithmException | InvalidKeyException | IllegalBlockSizeException |
                 BadPaddingException e) {
            throw new RuntimeException(e);
        }
    }

    public BigDecimal getMyBalance() {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        UUID userId = UUID.fromString(auth.getName());

        return cardRepository.findAllByUserID(userId, null)
                .stream()
                .map(Card::getBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }


    @Transactional
    public void deleteCardByNumber(String number){
        try {
            var entityNumberCard = converterToDTOService.converterNumberCardFromDTOToEntity(number);
            entityNumberCard = cardEncryptService.encrypt(entityNumberCard);
            cardRepository.deleteById(entityNumberCard);
            cardNumberGenerate.removeCardNumber(number);
        } catch (NoSuchPaddingException | NoSuchAlgorithmException | InvalidKeyException | IllegalBlockSizeException |
                 BadPaddingException e) {
            throw new RuntimeException(e);
        }
    }
}
