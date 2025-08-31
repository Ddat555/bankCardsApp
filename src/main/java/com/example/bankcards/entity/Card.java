package com.example.bankcards.entity;

import com.example.bankcards.util.CardStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;
import java.sql.Timestamp;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "card_table")
public class Card {
    @Id
    @Column(nullable = false)
    private String number;
    @ManyToOne
    @JoinColumn(nullable = false, updatable = false)
    private User user;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CardStatus cardStatus;
    @Column(nullable = false)
    private Timestamp activeBefore;
    @Column(nullable = false)
    private BigDecimal balance;
}
