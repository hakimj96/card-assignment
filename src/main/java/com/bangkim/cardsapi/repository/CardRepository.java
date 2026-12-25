package com.bangkim.cardsapi.repository;

import com.bangkim.cardsapi.entity.Card;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CardRepository extends JpaRepository<Card, Long> {
}
