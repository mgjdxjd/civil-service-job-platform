// AI API工具类：封装DeepSeek API的调用逻辑，处理HTTP请求和响应解析
package com.graduation.ai.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.graduation.ai.entity.AiConfig;
import com.graduation.ai.mapper.AiConfigMapper;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.*;

@Component
public class AiApiUtil {

    @Autowired
    private AiConfigMapper aiConfigMapper;

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * 向 DeepSeek 大模型发送请求并返回文本回复
     * @param prompt 用户提示词
     * @return AI 生成的文本
     */
    public String sendRequest(String prompt) {
        // 1. 读取数据库中的 API 配置
        AiConfig config = null;
        try {
            config = aiConfigMapper.selectById(1);
        } catch (Exception e) {
            System.err.println("读取AI配置失败: " + e.getMessage());
        }
        
        if (config == null || config.getStatus() == 0 || config.getApiKey() == null || config.getApiKey().trim().isEmpty()) {
            return "AI 服务未配置或已禁用。请在数据库 ai_config 表中配置有效的 API Key。";
        }

        try (CloseableHttpClient client = HttpClients.createDefault()) {
            // 2. 构建 DeepSeek API 请求
            HttpPost post = new HttpPost("https://api.deepseek.com/chat/completions");
            
            // 设置超时时间：连接5秒，读取60秒（AI响应可能较慢）
            RequestConfig requestConfig = RequestConfig.custom()
                    .setConnectTimeout(5000)
                    .setSocketTimeout(60000)
                    .build();
            post.setConfig(requestConfig);
            
            post.setHeader("Content-Type", "application/json");
            post.setHeader("Authorization", "Bearer " + config.getApiKey().trim());

            // 3. 构建请求体（与 OpenAI 格式兼容）
            Map<String, Object> body = new HashMap<>();
            body.put("model", config.getModelName() != null ? config.getModelName() : "deepseek-chat");
            body.put("temperature", config.getTemperature() != null ? config.getTemperature() : 0.7);
            body.put("max_tokens", config.getMaxTokens() != null ? config.getMaxTokens() : 2000);
            body.put("stream", false);

            List<Map<String, String>> messages = new ArrayList<>();
            messages.add(Map.of("role", "user", "content", prompt));
            body.put("messages", messages);

            String json = objectMapper.writeValueAsString(body);
            System.out.println("[AI] 正在调用 DeepSeek API...");
            post.setEntity(new StringEntity(json, StandardCharsets.UTF_8));

            // 4. 发送请求并获取响应
            try (CloseableHttpResponse response = client.execute(post)) {
                int statusCode = response.getStatusLine().getStatusCode();
                String resultStr = EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);
                
                System.out.println("[AI] API 响应状态码: " + statusCode);
                
                // 检查HTTP状态码
                if (statusCode != 200) {
                    System.err.println("[AI] DeepSeek API 返回错误: " + resultStr);
                    return "AI 服务调用失败（HTTP " + statusCode + "），请检查 API Key 是否有效。";
                }
                
                // 5. 解析 DeepSeek 的响应
                JsonNode root = objectMapper.readTree(resultStr);
                
                // 检查是否有错误信息
                if (root.has("error")) {
                    String errorMsg = root.get("error").get("message").asText();
                    System.err.println("[AI] DeepSeek API 错误: " + errorMsg);
                    return "AI 服务返回错误: " + errorMsg;
                }
                
                // 正常解析响应
                if (root.has("choices") && root.get("choices").size() > 0) {
                    JsonNode choice = root.get("choices").get(0);
                    if (choice.has("message") && choice.get("message").has("content")) {
                        String content = choice.get("message").get("content").asText();
                        System.out.println("[AI] 成功获取AI回复，长度: " + content.length());
                        return content;
                    }
                }
                
                return "AI 服务返回数据格式异常，请稍后重试。";
            }

        } catch (java.net.SocketTimeoutException e) {
            System.err.println("[AI] DeepSeek API 请求超时: " + e.getMessage());
            return "AI 服务响应超时，请稍后重试。";
        } catch (java.net.ConnectException e) {
            System.err.println("[AI] 无法连接到 DeepSeek API: " + e.getMessage());
            return "无法连接到 AI 服务，请检查网络连接。";
        } catch (Exception e) {
            System.err.println("[AI] DeepSeek API 调用失败: " + e.getMessage());
            e.printStackTrace();
            return "AI 服务暂时不可用，请稍后再试。错误信息: " + e.getMessage();
        }
    }
}
