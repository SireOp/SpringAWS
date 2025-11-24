package com.example.springaws;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.Clock;
import java.time.Instant;
import java.util.Map;

@Service
public class ExternalApiService {

    private final RestTemplate restTemplate;
    private final Clock clock;

    // ✅ Constructor injection: Spring wires the beans here
    public ExternalApiService(RestTemplate restTemplate, Clock clock) {
        this.restTemplate = restTemplate;
        this.clock = clock;
    }

    // Example: get current server time using injected Clock
    public Instant getCurrentTime() {
        return Instant.now(clock);
    }

    // Example: call a public test API (jsonplaceholder)
    public Map<String, Object> fetchPostById(long id) {
        String url = "https://jsonplaceholder.typicode.com/posts/{id}";
// Real DTO later
        return restTemplate.getForObject(url, Map.class, id);
    }
}
