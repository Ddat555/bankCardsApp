package com.example.bankcards.service;

import com.example.bankcards.util.CardEncryptService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class
)
public class CardEncryptServiceTest {


    private CardEncryptService cardEncryptService;

    @BeforeEach
    void before() {
        cardEncryptService = new CardEncryptService("1234567812345678");
    }

    @Test
    void encryptAndDecryptTest() throws Exception {
        String number = "1111222233334444";

        String encrypted = cardEncryptService.encrypt(number);
        String decrypted = cardEncryptService.decrypt(encrypted);

        assertThat(decrypted).isEqualTo(number);
    }
}
