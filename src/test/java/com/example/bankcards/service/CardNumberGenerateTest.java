package com.example.bankcards.service;

import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.util.CardNumberGenerate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
public class CardNumberGenerateTest {

    @Mock
    private CardRepository cardRepository;

    private CardNumberGenerate generator;

    @BeforeEach
    void before() {
        generator = new CardNumberGenerate(cardRepository);
    }

    @Test
    void generateTest() {
        String num1 = generator.generate();
        String num2 = generator.generate();

        assertThat(num1).hasSize(16);
        assertThat(num2).hasSize(16);
        assertThat(num1).isNotEqualTo(num2);
    }

    @Test
    void removeCardNumberTest() {
        String number = generator.generate();
        generator.removeCardNumber(number);
        generator.generate();
    }
}
