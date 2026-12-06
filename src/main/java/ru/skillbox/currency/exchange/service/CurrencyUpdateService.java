package ru.skillbox.currency.exchange.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.skillbox.currency.exchange.dto.response.CurrencyResponse;
import ru.skillbox.currency.exchange.entity.Currency;
import ru.skillbox.currency.exchange.integration.CbrClient;
import ru.skillbox.currency.exchange.integration.dto.Valute;
import ru.skillbox.currency.exchange.repository.CurrencyRepository;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CurrencyUpdateService {
    private final CbrClient cbrClient;
    private final CurrencyRepository currencyRepository;

    @Transactional
    public void updateCurrencies() {
        CurrencyResponse response;
        try {
            response = cbrClient.fetchCurrencies();
        } catch (Exception e) {
            log.error("Unable to get data from CBR API", e);
            return;
        }
        if (response == null || response.getCurrencies() == null
                || response.getCurrencies().isEmpty()) {
            log.warn("CBR API returned empty list");
            return;
        }

        int created = 0;
        int updated = 0;

        List<Valute> currencies = response.getCurrencies();
        for (Valute valute : currencies) {
            Double rate = parseRate(valute.getValue());
            if (rate == null) {
                log.warn("Unable to parse rate for {}", valute.getCharCode());
                continue;
            }

            Currency currency = currencyRepository.findByIsoNumCode(valute.getNumCode())
                    .orElseGet(() -> {
                        Currency c = new Currency();
                        c.setIsoNumCode(valute.getNumCode());
                        return c;
                    });

            boolean isNew = currency.getId() == null;

            currency.setIsoLiteralCode(valute.getCharCode());
            currency.setNominal(valute.getNominal());
            currency.setName(valute.getName());
            currency.setValue(rate);
            currencyRepository.save(currency);

            if (isNew) {
                created++;
            } else {
                updated++;
            }
        }

        log.info("Update performed: created {}, updated {}", created, updated);
    }

    private Double parseRate(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return Double.valueOf(raw.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
