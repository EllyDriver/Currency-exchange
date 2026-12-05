package ru.skillbox.currency.exchange.integration;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.Unmarshaller;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import ru.skillbox.currency.exchange.integration.dto.ValCurs;
import ru.skillbox.currency.exchange.integration.dto.Valute;

import java.io.StringReader;
import java.util.List;

@Component
@RequiredArgsConstructor
public class CbrClient {
    @Value("${XML}")
    private String cbrUrl;
    private final RestTemplate restTemplate;
    /*
    public CbrClient(RestTemplate restTemplate,
                     @Value("${XML}") String cbrUrl) {
        this.restTemplate = restTemplate;
        this.cbrUrl = cbrUrl;
    }*/

    public List<Valute> fetchCurrencies() throws Exception {
        String xml = restTemplate.getForObject(cbrUrl, String.class);

        JAXBContext context = JAXBContext.newInstance(ValCurs.class);
        Unmarshaller unmarshaller = context.createUnmarshaller();
        ValCurs valCurs = (ValCurs) unmarshaller.unmarshal(new StringReader(xml));

        return valCurs.getValutes();
    }
}
