package com.arklab.arklab_test_spring_gradle;

import java.time.Duration;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class StatusController {

    private static final Instant START_TIME = Instant.now();

    @Value("${server.port:8080}")
    private String serverPort;

    public record EchoRequest(String name, Integer count) {}

    @GetMapping("/")
    public Map<String, Object> status() {
        Instant now = Instant.now();
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("service", "arklab-test-spring-gradle");
        body.put("buildTool", "gradle");
        body.put("status", "ok");
        body.put("javaVersion", System.getProperty("java.version"));
        body.put("serverPort", serverPort);
        body.put("maxHeapMB", Math.round(Runtime.getRuntime().maxMemory() / (1024.0 * 1024.0)));
        body.put("javaToolOptions", System.getenv().getOrDefault("JAVA_TOOL_OPTIONS", "not set"));
        body.put("message", System.getenv().getOrDefault("SPRING_TEST_MESSAGE", "default-gradle-message"));
        body.put("springDatasourceUrl", System.getenv().getOrDefault("SPRING_DATASOURCE_URL", "not set"));
        body.put("uptimeSeconds", Duration.between(START_TIME, now).getSeconds());
        body.put("timestamp", now.toString());
        return body;
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        return Map.of("ok", true);
    }

    @PostMapping("/api/echo")
    public Map<String, Object> echo(@RequestBody EchoRequest request) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("name", request.name());
        body.put("count", request.count() != null ? request.count() : 1);
        body.put("timestamp", Instant.now().toString());
        return body;
    }
}
