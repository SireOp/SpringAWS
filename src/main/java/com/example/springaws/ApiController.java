package com.example.springaws;

import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class ApiController {

    private final ExternalApiService externalApiService;

    // ✅ Constructor injection again
    public ApiController(ExternalApiService externalApiService) {
        this.externalApiService = externalApiService;
    }

    // Simple endpoint: shows time from injected Clock bean
    @GetMapping("/time")
    public Map<String, Object> getCurrentTime() {
        Instant now = externalApiService.getCurrentTime();
        return Map.of(
                "nowUtc", now.toString()
        );
    }

    // External API call using injected RestTemplate
    @GetMapping("/posts/{id}")
    public Map<String, Object> getPost(@PathVariable long id) {
        return externalApiService.fetchPostById(id);
    }
}
