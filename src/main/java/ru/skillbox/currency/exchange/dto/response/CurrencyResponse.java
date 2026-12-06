package ru.skillbox.currency.exchange.dto.response;

import lombok.Getter;
import lombok.Setter;
import ru.skillbox.currency.exchange.integration.dto.Valute;

import java.util.List;

@Getter
@Setter
public class CurrencyResponse {
    private List<Valute> currencies;
}
