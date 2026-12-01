package com.graduation.ai.controller;

import com.graduation.ai.util.AiApiUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 前端 AI 代理接口。
 *
 * 背景：早期前端直接调用 https://api.deepseek.com 并把 API Key 写在源码里，
 * 一旦仓库公开密钥就会泄露。现在改为前端请求本服务，由服务端从 ai_config 表
 * 取密钥完成调用，前端不持有任何密钥。
 *
 * 为了兼容前端已有的 OpenAI 风格解析逻辑，返回值形状保持：
 * { "choices": [ { "message": { "role": "assistant", "content": "..." } } ] }
 */
@RestController
@RequestMapping("/proxy")
public class AiProxyController {

    @Autowired
    private AiApiUtil aiApiUtil;

    @PostMapping("/chat")
    public Map<String, Object> chat(@RequestBody Map<String, Object> body) {
        String prompt = extractPrompt(body);
        String answer = aiApiUtil.sendRequest(prompt);

        Map<String, Object> message = new HashMap<>();
        message.put("role", "assistant");
        message.put("content", answer);

        Map<String, Object> choice = new HashMap<>();
        choice.put("index", 0);
        choice.put("message", message);

        List<Map<String, Object>> choices = new ArrayList<>();
        choices.add(choice);

        Map<String, Object> response = new HashMap<>();
        response.put("choices", choices);
        return response;
    }

    /**
     * 兼容两种入参：
     * 1) OpenAI 风格 { "messages": [ {role, content}, ... ] } —— 取最后一条 user 内容作为 prompt
     * 2) 简单风格 { "question": "..." }
     */
    @SuppressWarnings("unchecked")
    private String extractPrompt(Map<String, Object> body) {
        if (body == null) {
            return "";
        }

        Object messagesObj = body.get("messages");
        if (messagesObj instanceof List) {
            List<Map<String, Object>> messages = (List<Map<String, Object>>) messagesObj;
            StringBuilder systemPart = new StringBuilder();
            String userPart = null;
            for (Map<String, Object> msg : messages) {
                Object role = msg.get("role");
                Object content = msg.get("content");
                if (content == null) {
                    continue;
                }
                if ("system".equals(role)) {
                    systemPart.append(content).append('\n');
                } else if ("user".equals(role)) {
                    userPart = String.valueOf(content);
                }
            }
            if (userPart != null) {
                return systemPart.length() > 0 ? systemPart + "\n" + userPart : userPart;
            }
        }

        Object question = body.get("question");
        if (question != null) {
            return String.valueOf(question);
        }

        Object prompt = body.get("prompt");
        return prompt != null ? String.valueOf(prompt) : "";
    }
}
