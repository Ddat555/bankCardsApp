package com.example.bankcards.service;

import com.example.bankcards.exception.CardIsBlockedException;
import com.example.bankcards.exception.CardNotFoundException;
import com.example.bankcards.exception.InvalidAmountException;
import com.example.bankcards.exception.SameAccountTransferException;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.util.CardEncryptService;
import com.example.bankcards.util.CardStatus;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import java.math.BigDecimal;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;

@Service
@RequiredArgsConstructor
public class TransferService {

    private final CardRepository cardRepository;
    private final CardEncryptService cardEncryptService;
    private final ConverterToDTOService converterToDTOService;

    @Transactional
    public void transfer(String fromNumberCard, String toNumberCard, BigDecimal amount){
        try {
            if(amount.compareTo(BigDecimal.ZERO) <= 0)
                throw new InvalidAmountException("Сумма должна быть положительной");
            if(fromNumberCard.equals(toNumberCard))
                throw new SameAccountTransferException("Нельзя делать перевод на ту же карту");
            var cardFromNumber = converterToDTOService.converterNumberCardFromDTOToEntity(fromNumberCard);
            var cardToNumber = converterToDTOService.converterNumberCardFromDTOToEntity(toNumberCard);
            var cardFrom = cardRepository.findById(cardEncryptService.encrypt(cardFromNumber)).orElseThrow(() -> new CardNotFoundException("Карта с таким номером не найдена"));
            var cardTo = cardRepository.findById(cardEncryptService.encrypt(cardToNumber)).orElseThrow(() -> new CardNotFoundException("Карта с таким номером не найден"));
            if(cardTo.getCardStatus() == CardStatus.BLOCKED || cardFrom.getCardStatus() == CardStatus.BLOCKED)
                throw new CardIsBlockedException("Карта на которую или с которой вы пытаетесь перевести средства - заблокирована");
            if(cardFrom.getBalance().compareTo(amount) < 0)
                throw new SameAccountTransferException("На балансе недостаточно средств");
            cardFrom.setBalance(cardFrom.getBalance().subtract(amount));
            cardTo.setBalance(cardTo.getBalance().add(amount));
            cardRepository.save(cardFrom);
            cardRepository.save(cardTo);
        } catch (NoSuchPaddingException | IllegalBlockSizeException | NoSuchAlgorithmException | BadPaddingException |
                 InvalidKeyException e) {
            throw new RuntimeException(e);
        }

    }
}
