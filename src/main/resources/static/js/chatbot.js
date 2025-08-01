$(document).ready(function () {
    // 1. 버튼(카드) 클릭
    $(".grid-card").on("click", function () {
        sendUserMessage($(this).data("question"));
    });

    // 2. 엔터로 질문 전송
    $(".question-input").on("keydown", function (e) {
        if (e.key === "Enter" && $(this).val().trim() !== "") {
            sendUserMessage($(this).val().trim());
            $(this).val(""); // 입력창 비우기
        }
    });

    // 3. 전송 버튼(이미지) 클릭
    $(".input-img").on("click", function () {
        const input = $(".question-input");
        const question = input.val().trim();
        if (question) {
            sendUserMessage(question);
            input.val(""); // 입력창 비우기
        }
    });

    // === 공통으로 쓸 함수 ===
    function sendUserMessage(question) {
        // 사용자 메시지 출력
        const userMessageHtml = `
            <div class="chatuser">
                <div class="chatuser-message">${question}</div>
                <span class="timestamp-user">
                    ${new Date().toLocaleTimeString([], { hour: "2-digit", minute: "2-digit" })}
                </span>
            </div>
        `;
        $(".chat-box").append(userMessageHtml);

        // 서버에 질문 보내기
        $.ajax({
            type: "POST",
            url: "/chat/chatbot",
            data: JSON.stringify({ message: question }),
            contentType: "application/json",
            success: function (response) {
                const botMessageHtml = `
                    <div class="chatbot">
                        <div class="chatbot-message-answer">
                            <p>${response.reply}</p>
                        </div>
                        <span class="timestamp-bot">
                            ${new Date().toLocaleTimeString([], { hour: "2-digit", minute: "2-digit" })}
                        </span>
                    </div>
                `;
                $(".chat-box").append(botMessageHtml);
                $(".chat-box-wrap").scrollTop($(".chat-box-wrap")[0].scrollHeight);
            },
            error: function (xhr, status, error) {
                const errorHtml = `
                    <div class="chatbot">
                        <div class="chatbot-message-answer">
                            <p>답변을 불러오지 못했습니다.</p>
                        </div>
                    </div>
                `;
                $(".chat-box").append(errorHtml);
                $(".chat-box-wrap").scrollTop($(".chat-box-wrap")[0].scrollHeight);
            }
        });
    }
});
