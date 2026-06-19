package com.example.sajubot.controller;

import com.example.sajubot.kakao.KakaoResponseBuilder;
import com.example.sajubot.model.Interpretation;
import com.example.sajubot.service.FortuneService;
import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/kakao")
public class KakaoSkillController {

    private final FortuneService fortuneService;
    private final KakaoResponseBuilder responseBuilder;

    public KakaoSkillController(FortuneService fortuneService, KakaoResponseBuilder responseBuilder) {
        this.fortuneService = fortuneService;
        this.responseBuilder = responseBuilder;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "ok");
    }

    @PostMapping("/skill")
    public ResponseEntity<Map<String, Object>> skill(@RequestBody JsonNode request) {
        String utterance = extractUtterance(request);
        Interpretation interpretation = fortuneService.handle(utterance);
        return ResponseEntity.ok(responseBuilder.simpleText(interpretation.text()));
    }

    private String extractUtterance(JsonNode request) {
        JsonNode utterance = request.at("/userRequest/utterance");
        if (!utterance.isMissingNode() && utterance.isTextual()) {
            return utterance.asText();
        }

        JsonNode actionParams = request.at("/action/params");
        if (actionParams.isObject() && actionParams.fields().hasNext()) {
            StringBuilder builder = new StringBuilder();
            actionParams.fields().forEachRemaining(entry -> builder.append(entry.getValue().asText()).append(' '));
            return builder.toString().trim();
        }

        return "";
    }
}
