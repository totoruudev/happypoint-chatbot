package com.happypoint.app.service;

import com.happypoint.app.repository.ChatLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ChatLogService {

    private final WebClient webClient;
    private final ChatLogRepository chatLogRepository;

    @Value("${openai.api.key}")
    private String openaiApiKey;

    public static final Map<String, String> presetAnswers = Map.of(
            "개인정보", "고객님의 개인정보는 안전하게 보호되고 있습니다. 개인정보 확인 또는 변경을 원하실 경우, [마이페이지 > 개인정보관리]에서 확인 가능합니다. 추가 문의가 있으시면 말씀해주세요!",
            "HP카드", "HP카드는 해피포인트 멤버십 카드입니다. 발급, 등록, 분실/재발급 관련 안내가 필요하시면 말씀해주세요. 온라인/오프라인에서 모두 사용 가능합니다!",
            "포인트", "해피포인트는 가맹점 이용 시 적립 및 사용이 가능합니다. 포인트 적립/사용 내역은 앱 또는 홈페이지 [포인트 조회] 메뉴에서 확인하실 수 있어요. 궁금한 내용이 있으신가요?",
            "주문결제", "주문 및 결제와 관련해 궁금한 점이 있으신가요? 결제 오류, 취소, 환불 등 문의사항을 알려주시면 자세히 안내해드릴게요.",
            "배달", "배달 주문은 해피오더 앱을 통해 이용하실 수 있습니다. 배달 가능 지역, 주문 상태, 배달 지연 등 궁금한 점을 말씀해주시면 확인해드리겠습니다.",
            "배송상품", "배송상품은 결제 완료 후 평균 2~3일 이내 발송됩니다. 배송조회 및 변경이 필요하시면 주문번호와 함께 문의해주세요.",
            "쿠폰", "쿠폰은 마이페이지 또는 쿠폰함에서 확인하실 수 있습니다. 쿠폰 사용 방법이나 유효기간 등 궁금한 점이 있으신가요?",
            "이벤트", "현재 진행 중인 이벤트는 해피포인트 앱 또는 홈페이지에서 확인하실 수 있습니다. 참여 방법이나 당첨자 발표, 경품 문의 등 궁금한 내용을 말씀해주세요!",
            "이용정책", "해피포인트 서비스 이용약관, 개인정보처리방침 등 정책 관련 내용은 홈페이지 하단 또는 앱 내 [이용약관] 메뉴에서 확인하실 수 있습니다. 필요한 정책 안내가 있으시면 말씀해주세요."
    );

    public String replyTo(String userInput) {
        String answer;

        if (presetAnswers.containsKey(userInput.trim())) {
            answer = presetAnswers.get(userInput.trim());
        } else {
            String systemPrompt = "해피포인트에 관한 것을 담당하는 상담원이니까," +
                    "해피포인트와 무관하거나 구현되지 않는 기능은 '지원되지 않습니다.' 라고 답해.";

            var messages = List.of(
                    Map.of("role", "system", "content", systemPrompt),
                    Map.of("role", "system", "content", userInput)
            );

            var chatRequest = Map.of(
                    "model", "gpt-4o",
                    "message", messages
            );

            answer = webClient.post()
                    .uri("https://api.openai.com/v1/chat/completions")
                    .header("Authorization", "Bearer " + openaiApiKey)
                    .header("Content-Type", "application/json")
                    .bodyValue(chatRequest)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .map(response -> {
                        var choices = (List<?>) response.get("choices");
                        if (choices != null && !choices.isEmpty()) {
                            var message = (Map<?, ?>) ((Map<?, ?>) choices.get(0)).get("message");
                            return message != null ? (String) message.get("content") : "GPT 응답이 없습니다.";
                        }
                        return "GPT 응답이 없습니다.";
                    })
                    .block();
        }
        return answer;
    }

}

