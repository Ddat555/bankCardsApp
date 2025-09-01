package com.example.bankcards.repository;

import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.User;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface CardRepository extends CrudRepository<Card, String> {
    @Query("select c from Card c where c.user.id = :userID")
    List<Card> findAllByUserID(@Param("userID") UUID userID, Pageable pageable);
    List<Card> findAll(Pageable pageable);
    @Modifying
    @Query("delete from Card c where c.user.id = :userId")
    void deleteAllByUserID(@Param("userId") UUID userID);
}
