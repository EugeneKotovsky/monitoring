package ru.netology.monitoring;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/demo")
public class DemoController {

    private final Counter customEndpointCalls;

    public DemoController(MeterRegistry meterRegistry) {
        customEndpointCalls = Counter.builder("demo.controller.custom.calls")
                .description("Number of calls to the custom metrics endpoint")
                .register(meterRegistry);
    }

    @GetMapping("/ok")
    public ResponseEntity<Map<String, String>> ok() {
        return ResponseEntity.ok(Map.of("status", "ok"));
    }

    @GetMapping("/not-found")
    public void notFound() {
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Demo resource was not found");
    }

    @GetMapping("/error")
    public void error() {
        throw new IllegalStateException("Demo internal server error");
    }

    @GetMapping("/custom-metric")
    public ResponseEntity<Map<String, String>> customMetric() {
        customEndpointCalls.increment();
        return ResponseEntity.ok(Map.of("status", "custom metric recorded"));
    }
}

