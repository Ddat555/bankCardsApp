package com.example.bankcards.service;

import com.example.bankcards.dto.CardCreateDTO;
import com.example.bankcards.dto.CardDTO;
import com.example.bankcards.dto.CardUpdateDTO;
import com.example.bankcards.dto.UserDTO;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.User;
import com.example.bankcards.exception.CardNotFoundException;
import com.example.bankcards.exception.UserNotFoundException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.util.CardEncryptService;
import com.example.bankcards.util.CardNumberGenerate;
import com.example.bankcards.util.CardStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CardServiceTest {

    @Mock
    private ConverterToDTOService converterToDTOService;
    @Mock
    private CardRepository cardRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private CardEncryptService cardEncryptService;
    @Mock
    private CardNumberGenerate cardNumberGenerate;

    @InjectMocks
    private CardService cardService;

    @Test
    void findAllCardTest() {
        Card card = new Card();
        CardDTO cardDTO = new CardDTO();
        Pageable pageable = PageRequest.of(0, 3);

        when(cardRepository.findAll(pageable)).thenReturn(List.of(card));
        when(converterToDTOService.cardConverter(card)).thenReturn(cardDTO);

        List<CardDTO> result = cardService.findAllCard(pageable);

        assertThat(result).hasSize(1);
        verify(cardRepository).findAll(pageable);
        verify(converterToDTOService).cardConverter(card);
    }

    @Test
    void findAllCardByUserTest() {
        Card card = new Card();
        UUID userId = UUID.randomUUID();
        CardDTO cardDTO = new CardDTO();
        Pageable pageable = PageRequest.of(0, 3);

        when(cardRepository.findAllByUserID(userId, pageable)).thenReturn(List.of(card));
        when(converterToDTOService.cardConverter(card)).thenReturn(cardDTO);

        List<CardDTO> result = cardService.findAllCardByUser(userId, pageable);

        assertThat(result).hasSize(1);
        verify(cardRepository).findAllByUserID(userId, pageable);
        verify(converterToDTOService).cardConverter(card);
    }

    @Test
    void findByNumberTest() {
        Card card = new Card();
        CardDTO cardDTO = new CardDTO();
        String number = "number1";

        when(cardRepository.findById(number)).thenReturn(Optional.of(card));
        when(converterToDTOService.cardConverter(card)).thenReturn(cardDTO);

        CardDTO result = cardService.findByNumber(number);

        assertThat(result).isEqualTo(cardDTO);
    }

    @Test
    void findByNumberWithException() {
        String number = "wrong";
        when(cardRepository.findById(number)).thenReturn(Optional.empty());

        assertThrows(CardNotFoundException.class, () -> cardService.findByNumber(number));
    }

    @Test
    void createCardTest() throws Exception {
        User user = new User();
        UUID userId = UUID.randomUUID();
        user.setId(userId);

        Card card = new Card();
        CardDTO cardDTO = new CardDTO();
        String rawNumber = "1111222233334444";
        String encryptedNumber = "ENC1111222233334444";

        CardCreateDTO createDTO = new CardCreateDTO();
        UserDTO userDTO = new UserDTO();
        userDTO.setId(userId);
        createDTO.setUserDTO(userDTO);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(cardNumberGenerate.generate()).thenReturn(rawNumber);
        when(cardEncryptService.encrypt(rawNumber)).thenReturn(encryptedNumber);
        when(cardRepository.save(any(Card.class))).thenReturn(card);
        when(converterToDTOService.cardConverter(card)).thenReturn(cardDTO);

        CardDTO result = cardService.createCard(createDTO);

        assertThat(result).isEqualTo(cardDTO);
        verify(cardRepository).save(any(Card.class));
    }

    @Test
    void createCardWithException() {
        UUID userId = UUID.randomUUID();
        CardCreateDTO createDTO = new CardCreateDTO();
        UserDTO userDTO = new UserDTO();
        userDTO.setId(userId);
        createDTO.setUserDTO(userDTO);

        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> cardService.createCard(createDTO));
    }

    @Test
    void updateCardTest() throws Exception {
        Card card = new Card();
        CardDTO cardDTO = new CardDTO();
        CardUpdateDTO updateDTO = new CardUpdateDTO();
        updateDTO.setNumber("1111 2222 3333 4444");
        updateDTO.setCardStatus(CardStatus.ACTIVE);
        updateDTO.setBalance(BigDecimal.TEN);

        String encryptedNumber = "ENC1111222233334444";

        when(cardEncryptService.encrypt("1111222233334444")).thenReturn(encryptedNumber);
        when(cardRepository.findById(encryptedNumber)).thenReturn(Optional.of(card));
        when(cardRepository.save(card)).thenReturn(card);
        when(converterToDTOService.cardConverter(card)).thenReturn(cardDTO);
        when(converterToDTOService.converterNumberCardFromDTOToEntity(updateDTO.getNumber()))
                .thenReturn("1111222233334444");

        CardDTO result = cardService.updateCard(updateDTO);

        assertThat(result).isEqualTo(cardDTO);
    }

    @Test
    void updateCardWithException() throws Exception {
        CardUpdateDTO updateDTO = new CardUpdateDTO();
        updateDTO.setNumber("1111 2222 3333 4444");

        String encryptedNumber = "ENC1111222233334444";
        when(cardEncryptService.encrypt("1111222233334444")).thenReturn(encryptedNumber);
        when(cardRepository.findById(encryptedNumber)).thenReturn(Optional.empty());
        when(converterToDTOService.converterNumberCardFromDTOToEntity(updateDTO.getNumber()))
                .thenReturn("1111222233334444");

        assertThrows(CardNotFoundException.class, () -> cardService.updateCard(updateDTO));
    }
}
