package org.example.zadanieempik.coupon;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.example.zadanieempik.coupon.ex.CountryResolutionException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Component
public class CountryResolverIpWhoIs implements CountryResolver {

    private final RestTemplate restTemplate;

    private final String url;

    public CountryResolverIpWhoIs(RestTemplateBuilder restTemplateBuilder, @Value("${coupon.resolver.ip-who-is.url}") String url) {
        this.restTemplate = restTemplateBuilder.build();
        this.url = url;
    }

    @Override
    public String resolveCountryCode(String addressIp) {
        try {
            ResponseEntity<IpWhoIsResponse> response = restTemplate.getForEntity(url + "/" + addressIp, IpWhoIsResponse.class);
            IpWhoIsResponse body = response.getBody();
            if (body == null || !body.success() || body.countryCode() == null || body.countryCode().isBlank()) {
                throw new CountryResolutionException();
            }
            return body.countryCode();
        } catch (RestClientException ex) {
            throw new CountryResolutionException(ex);
        }

    }

    private record IpWhoIsResponse(
            boolean success,
            @JsonProperty("country_code") String countryCode
    ) {
    }
}
