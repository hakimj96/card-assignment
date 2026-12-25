package com.bangkim.cardsapi.service;

import com.bangkim.cardsapi.dto.CardResponse;
import com.bangkim.cardsapi.dto.CreateCardRequest;
import com.bangkim.cardsapi.dto.PageResponse;
import com.bangkim.cardsapi.dto.UpdateCardRequest;
import com.bangkim.cardsapi.entity.Card;
import com.bangkim.cardsapi.exception.CardNotFoundException;
import com.bangkim.cardsapi.logging.LogSanitizer;
import com.bangkim.cardsapi.repository.CardRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CardService {

    private static final int PAGE_SIZE = 10;

    private final CardRepository cardRepository;

    public CardService(CardRepository cardRepository) {
        this.cardRepository = cardRepository;
    }

    @Transactional
    public CardResponse create(CreateCardRequest request) {
        Card card = new Card(
                request.cardholderName(),
                LogSanitizer.maskCardNumbers(request.cardNumber()),
                request.cardType(),
                request.creditLimit());
        return CardResponse.from(cardRepository.save(card));
    }

    @Transactional
    public CardResponse update(Long id, UpdateCardRequest request) {
        Card card = findCard(id);
        card.update(request.cardholderName(), request.cardType(), request.status(), request.creditLimit());
        // flush so updatedAt is refreshed in the response
        return CardResponse.from(cardRepository.saveAndFlush(card));
    }

    @Transactional(readOnly = true)
    public CardResponse getById(Long id) {
        return CardResponse.from(findCard(id));
    }

    @Transactional(readOnly = true)
    public PageResponse<CardResponse> getPage(int page) {
        PageRequest pageRequest = PageRequest.of(page - 1, PAGE_SIZE, Sort.by("id"));
        return PageResponse.from(cardRepository.findAll(pageRequest).map(CardResponse::from));
    }

    private Card findCard(Long id) {
        return cardRepository.findById(id).orElseThrow(() -> new CardNotFoundException(id));
    }
}
