package ru.skillbox.currency.exchange.service;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CurrencyUpdateScheduler {
    private final CurrencyUpdateService currencyUpdateService;

    @Scheduled(cron = "0 */5 * * * ?")
    public void updateCurrenciesHourly() {
        currencyUpdateService.updateCurrencies();
    }
}
