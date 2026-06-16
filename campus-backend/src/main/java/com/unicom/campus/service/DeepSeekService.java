package com.unicom.campus.service;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONArray;
import com.alibaba.fastjson2.JSONObject;
import com.unicom.campus.config.DeepSeekProperties;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.BufferedReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * DeepSeek API 流式调用服务
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DeepSeekService {

    private final DeepSeekProperties props;

    private static final MediaType JSON_TYPE = MediaType.parse("application/json; charset=utf-8");

    private final OkHttpClient client = new OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(120, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build();

    /**
     * 流式调用 DeepSeek API，通过 SseEmitter 将内容推送给前端
     *
     * @param messages     历史消息列表（含 role 和 content）
     * @param systemPrompt 当前登录用户角色对应的系统提示词
     * @param emitter      SSE 发射器
     */
    public void streamChat(List<Map<String, String>> messages,
                           String systemPrompt,
                           SseEmitter emitter) {
        // 0. 校验 API Key 是否已配置（占位符含中文会被 OkHttp 拒绝，提前给出友好提示）
        String apiKey = props.getApiKey();
        if (apiKey == null || apiKey.isBlank() || !apiKey.startsWith("sk-")
                || !apiKey.chars().allMatch(c -> c < 128)) {
            try {
                String hint = "AI助手尚未配置 DeepSeek API Key，请联系管理员在后端配置后再试。";
                emitter.send(SseEmitter.event().data(
                        Base64.getEncoder().encodeToString(hint.getBytes(StandardCharsets.UTF_8))));
                emitter.complete();
            } catch (Exception ignored) {
                emitter.complete();
            }
            return;
        }

        // 1. 构建消息列表：system 提示词置顶 + 历史消息
        List<Map<String, String>> chatMessages = new ArrayList<>();
        Map<String, String> system = new LinkedHashMap<>();
        system.put("role", "system");
        system.put("content", systemPrompt);
        chatMessages.add(system);
        if (messages != null) {
            chatMessages.addAll(messages);
        }

        // 2. 构建请求体
        JSONObject reqBody = new JSONObject();
        reqBody.put("model", props.getModel());
        reqBody.put("messages", chatMessages);
        reqBody.put("stream", true);
        reqBody.put("max_tokens", props.getMaxTokens());
        reqBody.put("temperature", props.getTemperature());

        Request request = new Request.Builder()
                .url(props.getApiUrl())
                .addHeader("Authorization", "Bearer " + props.getApiKey())
                .addHeader("Content-Type", "application/json")
                .post(RequestBody.create(reqBody.toJSONString(), JSON_TYPE))
                .build();

        // 3. 发送请求并逐行读取流
        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful() || response.body() == null) {
                String err = response.body() != null ? response.body().string() : "";
                log.error("DeepSeek 请求失败, code={}, body={}", response.code(), err);
                emitter.send(SseEmitter.event().data("[AI服务暂时不可用，请稍后再试]"));
                emitter.complete();
                return;
            }

            BufferedReader reader = new BufferedReader(response.body().charStream());
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.isEmpty() || !line.startsWith("data:")) {
                    continue;
                }
                String data = line.substring(5).trim();
                if ("[DONE]".equals(data)) {
                    break;
                }
                String content = parseContent(data);
                if (content != null && !content.isEmpty()) {
                    // Base64 编码：避免内容含换行/特殊字符破坏 SSE 帧（前端会解码）
                    String encoded = Base64.getEncoder()
                            .encodeToString(content.getBytes(StandardCharsets.UTF_8));
                    emitter.send(SseEmitter.event().data(encoded));
                }
            }
            emitter.complete();
        } catch (Exception e) {
            log.error("DeepSeek 流式调用异常", e);
            emitter.completeWithError(e);
        }
    }

    /** 解析单帧 data 中的 choices[0].delta.content */
    private String parseContent(String data) {
        try {
            JSONObject obj = JSON.parseObject(data);
            JSONArray choices = obj.getJSONArray("choices");
            if (choices == null || choices.isEmpty()) {
                return null;
            }
            JSONObject delta = choices.getJSONObject(0).getJSONObject("delta");
            return delta == null ? null : delta.getString("content");
        } catch (Exception e) {
            log.warn("解析 DeepSeek 流式数据失败: {}", data);
            return null;
        }
    }
}
