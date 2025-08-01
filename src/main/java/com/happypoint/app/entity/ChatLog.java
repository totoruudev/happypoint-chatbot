package com.happypoint.app.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    // 채팅 번호
    private Long id;

    // 사용자, 챗봇 구분
    private String role;

    // 질문
    @Column(length = 255)
    private String chat_question;

    // 답변
    @Column(columnDefinition = "TEXT")
    private String chat_answer;

    // 채팅날짜
    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();
}
