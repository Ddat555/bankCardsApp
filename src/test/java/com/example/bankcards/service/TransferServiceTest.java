package com.example.bankcards.service;

import com.example.bankcards.entity.Card;
import com.example.bankcards.exception.CardIsBlockedException;
import com.example.bankcards.exception.CardNotFoundException;
import com.example.bankcards.exception.InvalidAmountException;
import com.example.bankcards.exception.SameAccountTransferException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.util.CardEncryptService;
import com.example.bankcards.util.CardStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class TransferServiceTest {

    @Mock
    private CardRepository cardRepository;
    @Mock
    private CardEncryptService cardEncryptService;
    @Mock
    private ConverterToDTOService converterToDTOService;

    @InjectMocks
    private TransferService transferService;

    private final String fromCardDto = "1111 2222 3333 4444";
    private final String toCardDto = "5555 6666 7777 8888";
    private final String fromCardRaw = "1111222233334444";
    private final String toCardRaw = "5555666677778888";
    private final String fromCardEnc = "ENC_FROM";
    private final String toCardEnc = "ENC_TO";

    @Test
    void transferTest() throws Exception {
        Card from = new Card();
        from.setBalance(BigDecimal.valueOf(100));
        from.setCardStatus(CardStatus.ACTIVE);

        Card to = new Card();
        to.setBalance(BigDecimal.valueOf(50));
        to.setCardStatus(CardStatus.ACTIVE);

        when(converterToDTOService.converterNumberCardFromDTOToEntity(fromCardDto)).thenReturn(fromCardRaw);
        when(converterToDTOService.converterNumberCardFromDTOToEntity(toCardDto)).thenReturn(toCardRaw);
        when(cardEncryptService.encrypt(fromCardRaw)).thenReturn(fromCardEnc);
        when(cardEncryptService.encrypt(toCardRaw)).thenReturn(toCardEnc);
        when(cardRepository.findById(fromCardEnc)).thenReturn(Optional.of(from));
        when(cardRepository.findById(toCardEnc)).thenReturn(Optional.of(to));

        transferService.transfer(fromCardDto, toCardDto, BigDecimal.TEN);

        assertThat(from.getBalance()).isEqualTo(BigDecimal.valueOf(90));
        assertThat(to.getBalance()).isEqualTo(BigDecimal.valueOf(60));
        verify(cardRepository).save(from);
        verify(cardRepository).save(to);
    }

    @Test
    void transferWithInvalidException() {
        assertThrows(InvalidAmountException.class,
                () -> transferService.transfer(fromCardDto, toCardDto, BigDecimal.ZERO));
    }

    @Test
    void transferWithSameException() {
        assertThrows(SameAccountTransferException.class,
                () -> transferService.transfer(fromCardDto, fromCardDto, BigDecimal.TEN));
    }

    @Test
    void transferWithNotFoundException() throws Exception {
        when(converterToDTOService.converterNumberCardFromDTOToEntity(fromCardDto)).thenReturn(fromCardRaw);
        when(cardEncryptService.encrypt(fromCardRaw)).thenReturn(fromCardEnc);
        when(cardRepository.findById(fromCardEnc)).thenReturn(Optional.empty());

        assertThrows(CardNotFoundException.class,
                () -> transferService.transfer(fromCardDto, toCardDto, BigDecimal.TEN));
    }

    @Test
    void transferWithBlockedException() throws Exception {
        Card from = new Card();
        Card to = new Card();
        from.setBalance(BigDecimal.valueOf(100));
        from.setCardStatus(CardStatus.BLOCKED);

        when(converterToDTOService.converterNumberCardFromDTOToEntity(fromCardDto)).thenReturn(fromCardRaw);
        when(converterToDTOService.converterNumberCardFromDTOToEntity(toCardDto)).thenReturn(toCardRaw);
        when(cardEncryptService.encrypt(fromCardRaw)).thenReturn(fromCardEnc);
        when(cardEncryptService.encrypt(toCardRaw)).thenReturn(toCardEnc);
        when(cardRepository.findById(fromCardEnc)).thenReturn(Optional.of(from));
        when(cardRepository.findById(toCardEnc)).thenReturn(Optional.of(to));

        assertThrows(CardIsBlockedException.class,
                () -> transferService.transfer(fromCardDto, toCardDto, BigDecimal.TEN));
    }

    @Test
    void transferWithNotMoneyException() throws Exception {
        Card from = new Card();
        from.setBalance(BigDecimal.ONE);
        from.setCardStatus(CardStatus.ACTIVE);

        Card to = new Card();
        to.setBalance(BigDecimal.TEN);
        to.setCardStatus(CardStatus.ACTIVE);

        when(converterToDTOService.converterNumberCardFromDTOToEntity(fromCardDto)).thenReturn(fromCardRaw);
        when(converterToDTOService.converterNumberCardFromDTOToEntity(toCardDto)).thenReturn(toCardRaw);
        when(cardEncryptService.encrypt(fromCardRaw)).thenReturn(fromCardEnc);
        when(cardEncryptService.encrypt(toCardRaw)).thenReturn(toCardEnc);
        when(cardRepository.findById(fromCardEnc)).thenReturn(Optional.of(from));
        when(cardRepository.findById(toCardEnc)).thenReturn(Optional.of(to));

        assertThrows(SameAccountTransferException.class,
                () -> transferService.transfer(fromCardDto, toCardDto, BigDecimal.TEN));
    }
}
