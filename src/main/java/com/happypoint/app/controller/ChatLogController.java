package com.happypoint.app.controller;

import com.happypoint.app.service.ChatLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Controller
@RequiredArgsConstructor
@RequestMapping("/chat")
@CrossOrigin("*")
public class ChatLogController {
    private final ChatLogService chatLogService;

    @GetMapping("/chatbot")
    public String chatPage(){
        return "chat/chatbot";
    }

    @PostMapping("/chatbot")
    public ResponseEntity<Map<String, String>> chat(@RequestBody Map<String, String> body) {
        String message = body.get("message");
        String reply = chatLogService.replyTo(message); // ✅ GPT 텍스트 응답만
        try {
            reply = chatLogService.replyTo(message);
            if (reply == null || reply.trim().isEmpty()) {
                reply = "지원되지 않는 질문입니다. 다른 질문을 해주세요!";
            }
        } catch (Exception e) {
            reply = "서버에 일시적 문제가 발생했습니다. 잠시 후 다시 시도해 주세요.";
            e.printStackTrace(); // 서버 로그 기록
        }
        return ResponseEntity.ok(Map.of("reply", reply));
    }
}

