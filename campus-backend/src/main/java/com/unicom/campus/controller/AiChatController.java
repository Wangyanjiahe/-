package com.unicom.campus.controller;

import com.unicom.campus.common.CurrentUser;
import com.unicom.campus.config.RolePromptConfig;
import com.unicom.campus.service.DeepSeekService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * AI 智能助手对话接口
 */
@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class AiChatController {

    private final DeepSeekService deepSeekService;
    private final CurrentUser currentUser;

    /** SSE 推送线程池 */
    private final ExecutorService executor = Executors.newCachedThreadPool();

    /**
     * SSE 流式对话接口
     * 请求体：{ "messages": [{"role":"user","content":"你好"}] }
     * 响应：text/event-stream 流
     */
    @PostMapping(value = "/chat", produces = MediaType.TEXT_EVENT_STREAM_VALUE + ";charset=UTF-8")
    @SuppressWarnings("unchecked")
    public SseEmitter chat(@RequestBody Map<String, Object> body) {
        // 根据当前登录用户角色选择系统提示词
        String role = currentUser.getRole();
        String systemPrompt = RolePromptConfig.getPrompt(role);

        // 取前端历史消息，仅保留最近 10 条
        List<Map<String, String>> messages = new ArrayList<>();
        Object raw = body.get("messages");
        if (raw instanceof List<?> list) {
            for (Object item : list) {
                if (item instanceof Map<?, ?> map) {
                    Object r = map.get("role");
                    Object c = map.get("content");
                    if (r != null && c != null) {
                        messages.add(Map.of("role", r.toString(), "content", c.toString()));
                    }
                }
            }
        }
        if (messages.size() > 10) {
            messages = messages.subList(messages.size() - 10, messages.size());
        }

        // 超时 2 分钟
        SseEmitter emitter = new SseEmitter(120_000L);
        final List<Map<String, String>> finalMessages = messages;
        // 异步执行，避免阻塞 Tomcat 工作线程
        executor.execute(() ->
                deepSeekService.streamChat(finalMessages, systemPrompt, emitter));
        return emitter;
    }
}
