// AiChatController.java
package com.csx.chinsesculture.controller;

import com.csx.chinsesculture.entity.ChatRequest;
import com.csx.chinsesculture.entity.ChatResponse;
import com.csx.chinsesculture.service.AiChatService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AiChatController {

    private final AiChatService aiChatService;

    @PostMapping("/chat")
    public ChatResponse chat(@RequestBody ChatRequest request) {
        log.info("========== Controller 收到请求 ==========");
        log.info("请求内容: {}", request);
        
        if (request == null || request.getMessage() == null || request.getMessage().trim().isEmpty()) {
            log.warn("请求消息为空");
            ChatResponse response = new ChatResponse();
            response.setSuccess(false);
            response.setError("问题不能为空");
            return response;
        }
        
        log.info("调用 AiChatService.chat(), 消息: {}, heritageId: {}, heritageName: {}", 
            request.getMessage(), request.getHeritageId(), request.getHeritageName());
        ChatResponse result = aiChatService.chat(request.getMessage().trim(), request.getHeritageId(), request.getHeritageName());
        log.info("Service 返回: success={}, answer={}", result.isSuccess(), 
            result.getAnswer() != null ? result.getAnswer().substring(0, Math.min(50, result.getAnswer().length())) : "null");
        return result;
    }

    @GetMapping("/health")
    public String health() {
        return "AI service is running";
    }
}
