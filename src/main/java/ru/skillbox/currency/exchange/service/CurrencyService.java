package ru.skillbox.currency.exchange.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.skillbox.currency.exchange.dto.CurrencyCutDto;
import ru.skillbox.currency.exchange.dto.CurrencyDto;
import ru.skillbox.currency.exchange.entity.Currency;
import ru.skillbox.currency.exchange.mapper.CurrencyMapper;
import ru.skillbox.currency.exchange.repository.CurrencyRepository;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CurrencyService {

    private final CurrencyMapper mapper;
    private final CurrencyRepository repository;

    public List<CurrencyCutDto> getAllCurrencies() {
        return repository.findAll()
                .stream()
                .map(mapper::toCurrencyCutDto)
                .toList();
    }

    public CurrencyDto getById(Long id) {
        log.info("CurrencyService method getById executed");
        Currency currency = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Currency not found with id: " + id));
        return mapper.convertToDto(currency);
    }

    public Double convertValue(Long value, String numCode) {
        log.info("CurrencyService method convertValue executed");
        Currency currency = repository.findByIsoNumCode(numCode)
                .orElseThrow(() -> new RuntimeException("Currency not found with NumCode: " + numCode));
        Long nominal = currency.getNominal();
        Double currencyValue = currency.getValue();
        if (nominal == null || nominal <= 0 || currencyValue == null || currencyValue <= 0) {
            throw new IllegalStateException(
                    "Invalid data for currency " + numCode + ": nominal = " + nominal +
                    ", currencyValue = " + currencyValue);
        }
        return value * (currencyValue / nominal);
    }

    public CurrencyDto create(CurrencyDto dto) {
        log.info("CurrencyService method create executed");
        return mapper.convertToDto(repository.save(mapper.convertToEntity(dto)));
    }
}
