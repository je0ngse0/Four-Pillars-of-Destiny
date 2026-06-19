package com.example.sajubot.controller;

import com.example.sajubot.kakao.KakaoResponseBuilder;
import com.example.sajubot.model.Interpretation;
import com.example.sajubot.service.KakaoConversationService;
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

    private final KakaoConversationService conversationService;
    private final KakaoResponseBuilder responseBuilder;

    public KakaoSkillController(KakaoConversationService conversationService, KakaoResponseBuilder responseBuilder) {
        this.conversationService = conversationService;
        this.responseBuilder = responseBuilder;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "ok");
    }

    @PostMapping("/skill")
    public ResponseEntity<Map<String, Object>> skill(@RequestBody Map<String, Object> request) {
        String userId = extractUserId(request);
        String utterance = extractUtterance(request);
        Interpretation interpretation = conversationService.handle(userId, utterance);
        return ResponseEntity.ok(responseBuilder.simpleText(interpretation.text()));
    }

    private String extractUserId(Map<String, Object> request) {
        Object userId = valueAt(request, "userRequest", "user", "id");
        if (userId instanceof String text && !text.isBlank()) {
            return text;
        }

        Object botUserKey = valueAt(request, "userRequest", "user", "properties", "botUserKey");
        if (botUserKey instanceof String text && !text.isBlank()) {
            return text;
        }

        Object plusfriendUserKey = valueAt(request, "userRequest", "user", "properties", "plusfriendUserKey");
        if (plusfriendUserKey instanceof String text && !text.isBlank()) {
            return text;
        }

        return "anonymous";
    }

    private String extractUtterance(Map<String, Object> request) {
        Object utterance = valueAt(request, "userRequest", "utterance");
        if (utterance instanceof String text) {
            return text;
        }

        Object actionParams = valueAt(request, "action", "params");
        if (actionParams instanceof Map<?, ?> params && !params.isEmpty()) {
            StringBuilder builder = new StringBuilder();
            params.values().forEach(value -> builder.append(value).append(' '));
            return builder.toString().trim();
        }

        return "";
    }

    private Object valueAt(Map<String, Object> request, String... path) {
        Object current = request;
        for (String segment : path) {
            if (!(current instanceof Map<?, ?> map)) {
                return null;
            }
            current = map.get(segment);
        }
        return current;
    }
}
