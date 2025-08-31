package com.example.bankcards.util;

import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.service.CardService;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class CardNumberGenerate {

    private final Random rnd = new Random();
    private final CardRepository cardRepository;
    private final Set<String> useCardNumber = Collections.synchronizedSet(new HashSet<>());

    @PostConstruct
    private void getActiveNumberCard(){
        cardRepository.findAll().forEach(card -> useCardNumber.add(card.getNumber()));
    }


    public String generate(){
        int attempt = 0;
        StringBuilder builder;
        do {
            builder = new StringBuilder();
            if(attempt > 1000)
                throw new RuntimeException();
            for(int i = 0; i < 16; i++) {
                builder.append(rnd.nextInt(0, 10));
            }
            attempt++;
        }while (useCardNumber.contains(builder.toString()));
        useCardNumber.add(builder.toString());
        return builder.toString();
    }

    public void removeCardNumber(String number){
        useCardNumber.remove(number);
    }
}
