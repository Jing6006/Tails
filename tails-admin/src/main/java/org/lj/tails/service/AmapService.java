package org.lj.tails.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
public class AmapService {

    private static final Logger log = LoggerFactory.getLogger(AmapService.class);
    private static final String REVERSE_GEOCODE_URL = "https://restapi.amap.com/v3/geocode/regeo";

    @Value("${amap.key:}")
    private String amapKey;

    private final RestTemplate restTemplate;

    public AmapService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public String reverseGeocode(double longitude, double latitude) {
        if (amapKey == null || amapKey.isBlank()) {
            log.warn("Amap API key is not configured, skipping reverse geocode");
            return null;
        }
        try {
            String location = longitude + "," + latitude;
            String url = REVERSE_GEOCODE_URL + "?key={key}&location={location}&extensions=base";
            Map<String, Object> result = restTemplate.getForObject(url, Map.class, amapKey, location);
            if (result != null && "1".equals(result.get("status"))) {
                Map<String, Object> regeocode = (Map<String, Object>) result.get("regeocode");
                if (regeocode != null) {
                    return (String) regeocode.get("formatted_address");
                }
            }
        } catch (Exception e) {
            log.error("Calling Amap reverse geocode failed", e);
        }
        return null;
    }
}
