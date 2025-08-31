package com.example.bankcards.service;

import com.example.bankcards.dto.CardDTO;
import com.example.bankcards.dto.UserDTO;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.User;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.UserRepository;
import com.example.bankcards.util.CardEncryptService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;

@Service
@RequiredArgsConstructor
public class ConverterToDTOService {

    private final CardEncryptService cardEncryptService;


    public UserDTO userConverter(User user){
        UserDTO userDTO = new UserDTO();
        userDTO.setId(user.getId());
        userDTO.setUserType(user.getUserType());
        return userDTO;
    }

    public CardDTO cardConverter(Card card){
        try {
            CardDTO cardDTO = new CardDTO();
            var cardNumber= cardEncryptService.decrypt(card.getNumber());
            cardDTO.setDEBUG_NUMBER(converterNumberCardFromEntityToDTOByDEBUG(cardNumber));
            cardDTO.setNumber(converterNumberCardFromEntityToDTO(cardNumber));
            cardDTO.setCardStatus(card.getCardStatus());
            cardDTO.setUserDTO(userConverter(card.getUser()));
            cardDTO.setBalance(card.getBalance());
            cardDTO.setActiveBefore(card.getActiveBefore());
            return cardDTO;
        } catch (NoSuchPaddingException | IllegalBlockSizeException | BadPaddingException | NoSuchAlgorithmException |
                 InvalidKeyException e) {
            throw new RuntimeException(e);
        }
    }

    public String converterNumberCardFromEntityToDTO(String number){
        StringBuilder stringBuilder = new StringBuilder();
        for(int i = 0; i < 3; i++){
            for(int j = 0; j < 4; j++){
                stringBuilder.append("*");
            }
            stringBuilder.append(" ");
        }
        for (char c : number.substring(12).toCharArray()){
            stringBuilder.append(c);
        }
        return stringBuilder.toString();
    }

    public String converterNumberCardFromDTOToEntity(String number){
        StringBuilder stringBuilder = new StringBuilder();
        for(char c : number.toCharArray()){
            if(c != ' ')
                stringBuilder.append(c);
        }
        return stringBuilder.toString();
    }

    private String converterNumberCardFromEntityToDTOByDEBUG(String number){
        StringBuilder stringBuilder = new StringBuilder();
        int index = 0;
        for (char c : number.toCharArray()){
            stringBuilder.append(c);
            index++;
            if(index % 4 == 0)
                stringBuilder.append(" ");
        }
        stringBuilder.deleteCharAt(stringBuilder.length()-1);
        return stringBuilder.toString();
    }
}
