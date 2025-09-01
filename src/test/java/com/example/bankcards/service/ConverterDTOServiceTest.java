package com.example.bankcards.service;

import com.example.bankcards.dto.CardDTO;
import com.example.bankcards.dto.UserDTO;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.User;
import com.example.bankcards.util.CardEncryptService;
import com.example.bankcards.util.CardStatus;
import com.example.bankcards.util.UserType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class ConverterDTOServiceTest {

    @Mock
    private CardEncryptService cardEncryptService;

    @InjectMocks
    private ConverterToDTOService converterToDTOService;

    @Test
    void userConverterTest() {
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setUserType(UserType.USER);

        UserDTO dto = converterToDTOService.userConverter(user);

        assertThat(dto.getId()).isEqualTo(user.getId());
        assertThat(dto.getUserType()).isEqualTo(UserType.USER);
    }

    @Test
    void cardConverterTest() throws Exception {
        User user = new User();
        user.setId(UUID.randomUUID());
        user.setUserType(UserType.USER);

        Card card = new Card();
        card.setUser(user);
        card.setNumber("encryptedNumber");
        card.setBalance(BigDecimal.TEN);
        card.setCardStatus(CardStatus.ACTIVE);
        card.setActiveBefore(Timestamp.from(Instant.now()));


        when(cardEncryptService.decrypt("encryptedNumber")).thenReturn("1111222233334444");

        CardDTO dto = converterToDTOService.cardConverter(card);

        assertThat(dto.getNumber()).isEqualTo("**** **** **** 4444");
        assertThat(dto.getDEBUG_NUMBER()).isEqualTo("1111 2222 3333 4444");
        assertThat(dto.getBalance()).isEqualTo(BigDecimal.TEN);
        assertThat(dto.getCardStatus()).isEqualTo(CardStatus.ACTIVE);
        assertThat(dto.getUserDTO().getId()).isEqualTo(user.getId());
    }

    @Test
    void converterNumberCardFromDTOToEntityTest() {
        String dtoNumber = "1111 2222 3333 4444";
        String entity = converterToDTOService.converterNumberCardFromDTOToEntity(dtoNumber);

        assertThat(entity).isEqualTo("1111222233334444");
    }

    @Test
    void converterNumberCardFromEntityToDTOTest() {
        String entityNumber = "1111222233334444";
        String masked = converterToDTOService.converterNumberCardFromEntityToDTO(entityNumber);

        assertThat(masked).isEqualTo("**** **** **** 4444");
    }
}
