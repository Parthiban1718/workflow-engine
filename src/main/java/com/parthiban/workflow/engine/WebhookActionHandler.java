package com.parthiban.workflow.engine;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.parthiban.workflow.entity.ActionType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Map;

/**
 * Oru URL ku POST request anuppum. Body kudukala na event context ah JSON ah anuppum.
 * Test panna https://webhook.site la oru free URL eduthukalam.
 */
@Component
public class WebhookActionHandler implements ActionHandler {

    private static final Logger log = LoggerFactory.getLogger(WebhookActionHandler.class);

    private final ObjectMapper objectMapper;
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    public WebhookActionHandler(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    public ActionType supports() {
        return ActionType.CALL_WEBHOOK;
    }

    @Override
    public void execute(Map<String, String> config, Map<String, Object> context) throws Exception {
        String url = config.get("url");
        if (url == null || url.isBlank()) {
            throw new IllegalArgumentException("CALL_WEBHOOK ku config la 'url' venum");
        }
        String body = config.containsKey("body")
                ? TemplateResolver.resolve(config.get("body"), context)
                : objectMapper.writeValueAsString(context);

        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(10))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        int code = response.statusCode();
        log.info("WEBHOOK CALLED -> url={}, status={}", url, code);

        if (code < 200 || code >= 300) {
            throw new IllegalStateException("Webhook fail aachu. HTTP status = " + code);
        }
    }
}
