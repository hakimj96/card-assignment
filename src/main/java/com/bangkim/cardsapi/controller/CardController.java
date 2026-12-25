package com.bangkim.cardsapi.controller;

import com.bangkim.cardsapi.dto.CardResponse;
import com.bangkim.cardsapi.dto.ConvertedLimitResponse;
import com.bangkim.cardsapi.dto.CreateCardRequest;
import com.bangkim.cardsapi.dto.PageResponse;
import com.bangkim.cardsapi.dto.UpdateCardRequest;
import com.bangkim.cardsapi.service.CardService;
import com.bangkim.cardsapi.service.CreditLimitService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/cards")
public class CardController {

    private final CardService cardService;
    private final CreditLimitService creditLimitService;

    public CardController(CardService cardService, CreditLimitService creditLimitService) {
        this.cardService = cardService;
        this.creditLimitService = creditLimitService;
    }

    @PostMapping
    public ResponseEntity<CardResponse> create(@Valid @RequestBody CreateCardRequest request) {
        CardResponse card = cardService.create(request);
        return ResponseEntity.created(URI.create("/api/v1/cards/" + card.id())).body(card);
    }

    @PutMapping("/{id}")
    public CardResponse update(@PathVariable Long id, @Valid @RequestBody UpdateCardRequest request) {
        return cardService.update(id, request);
    }

    @GetMapping("/{id}")
    public CardResponse getById(@PathVariable Long id) {
        return cardService.getById(id);
    }

    @GetMapping
    public PageResponse<CardResponse> getPage(
            @RequestParam(defaultValue = "1") @Min(1) @Max(1_000_000) int page) {
        return cardService.getPage(page);
    }

    @GetMapping("/{id}/converted-limit")
    public ConvertedLimitResponse getConvertedLimit(
            @PathVariable Long id,
            @RequestParam @Pattern(regexp = "[A-Z]{3}", message = "must be a 3-letter code such as USD") String currency) {
        return creditLimitService.convert(id, currency);
    }
}
