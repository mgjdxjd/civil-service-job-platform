package com.graduation.ai.service;

import com.graduation.ai.entity.AiChatHistory;
import com.graduation.ai.util.AiApiUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * AI服务单元测试
 */
@ExtendWith(MockitoExtension.class)
class AiServiceTest {

    @Mock
    private AiApiUtil aiApiUtil;

    @Mock
    private AiChatHistoryService chatHistoryService;

    @InjectMocks
    private AiService aiService;

    @BeforeEach
    void setUp() {
        // 个别用例（如 saveHistory）不会调用 sendRequest，这里用 lenient 避免严格桩检查报错
        lenient().when(aiApiUtil.sendRequest(anyString())).thenReturn("AI响应内容");
    }

    @Test
    @DisplayName("测试AI岗位解读")
    void testAnalyzePost() {
        String result = aiService.analyzePost(
                "测试岗位",
                "计算机科学与技术",
                "本科",
                "0.30",
                "15:1"
        );

        assertNotNull(result);
        assertEquals("AI响应内容", result);
        verify(aiApiUtil, times(1)).sendRequest(anyString());
    }

    @Test
    @DisplayName("测试AI岗位解读 - 参数为空")
    void testAnalyzePost_EmptyParams() {
        String result = aiService.analyzePost(null, null, null, null, null);

        assertNotNull(result);
        verify(aiApiUtil, times(1)).sendRequest(anyString());
    }

    @Test
    @DisplayName("测试AI个性化报考规划生成")
    void testGeneratePlan() {
        String result = aiService.generatePlan(
                "计算机科学与技术",
                "本科",
                "是",
                "北京市",
                "公务员"
        );

        assertNotNull(result);
        assertEquals("AI响应内容", result);
        verify(aiApiUtil, times(1)).sendRequest(anyString());
    }

    @Test
    @DisplayName("测试AI智能问答")
    void testChat() {
        String result = aiService.chat("如何备考公务员考试？");

        assertNotNull(result);
        assertEquals("AI响应内容", result);
        verify(aiApiUtil, times(1)).sendRequest(anyString());
    }

    @Test
    @DisplayName("测试AI智能问答 - 空问题")
    void testChat_EmptyQuestion() {
        String result = aiService.chat("");

        assertNotNull(result);
        verify(aiApiUtil, times(1)).sendRequest(anyString());
    }

    @Test
    @DisplayName("测试保存对话记录")
    void testSaveHistory() {
        aiService.saveHistory(1L, "用户问题", "AI回答", "chat");

        verify(chatHistoryService, times(1)).save(any(AiChatHistory.class));
    }

    @Test
    @DisplayName("测试保存对话记录 - 参数验证")
    void testSaveHistory_Params() {
        AiChatHistory capturedHistory = new AiChatHistory();
        
        doAnswer(invocation -> {
            AiChatHistory history = invocation.getArgument(0);
            capturedHistory.setUserId(history.getUserId());
            capturedHistory.setPrompt(history.getPrompt());
            capturedHistory.setAnswer(history.getAnswer());
            capturedHistory.setChatType(history.getChatType());
            return null;
        }).when(chatHistoryService).save(any(AiChatHistory.class));

        aiService.saveHistory(123L, "测试问题", "测试回答", "plan");

        assertEquals(123L, capturedHistory.getUserId());
        assertEquals("测试问题", capturedHistory.getPrompt());
        assertEquals("测试回答", capturedHistory.getAnswer());
        assertEquals("plan", capturedHistory.getChatType());
    }
}