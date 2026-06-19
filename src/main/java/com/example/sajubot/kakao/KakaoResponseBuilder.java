package com.example.sajubot.kakao;

import com.example.sajubot.model.FeatureType;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class KakaoResponseBuilder {

    public Map<String, Object> simpleText(String text) {
        return Map.of(
                "version", "2.0",
                "template", Map.of(
                        "outputs", List.of(Map.of(
                                "simpleText", Map.of("text", truncate(text))
                        )),
                        "quickReplies", quickReplies()
                )
        );
    }

    private List<Map<String, String>> quickReplies() {
        return List.of(
                reply(FeatureType.TODAY),
                reply(FeatureType.MONTH),
                reply(FeatureType.OVERALL),
                reply(FeatureType.COMPATIBILITY),
                reply(FeatureType.FUTURE_SPOUSE)
        );
    }

    private Map<String, String> reply(FeatureType featureType) {
        return Map.of(
                "label", featureType.label(),
                "action", "message",
                "messageText", featureType.label()
        );
    }

    private String truncate(String text) {
        if (text == null || text.length() <= 950) {
            return text;
        }
        return text.substring(0, 930) + "\n\n...내용이 길어 일부만 보여드렸어요.";
    }
}
