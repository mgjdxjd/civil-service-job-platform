package com.graduation.exam.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.graduation.exam.entity.ExamPassRate;
import com.graduation.exam.entity.ExamPost;
import com.graduation.exam.service.ExamPassRateService;
import com.graduation.exam.service.ExamPostService;
import com.graduation.exam.service.PredictService;
import com.graduation.exam.service.RecommendService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * 岗位管理控制器单元测试
 */
@ExtendWith(MockitoExtension.class)
class ExamPostControllerTest {

    @Mock
    private ExamPostService examPostService;

    @Mock
    private ExamPassRateService examPassRateService;

    @Mock
    private RecommendService recommendService;

    @Mock
    private PredictService predictService;

    @InjectMocks
    private ExamPostController examPostController;

    private ExamPost mockPost;
    private ExamPassRate mockRate;

    @BeforeEach
    void setUp() {
        mockPost = new ExamPost();
        mockPost.setId(1L);
        mockPost.setTitle("测试岗位");
        mockPost.setExamType("公务员");
        mockPost.setUnitName("测试单位");
        mockPost.setMajorRequire("计算机科学与技术");
        mockPost.setEducationRequire("本科");
        mockPost.setFreshRequire(0);
        mockPost.setArea("北京市");

        mockRate = new ExamPassRate();
        mockRate.setId(1L);
        mockRate.setPostId(1L);
        mockRate.setExamYear(2023);
        mockRate.setPassRate(0.25);
    }

    private void mockPostQuery(List<ExamPost> result) {
        @SuppressWarnings("unchecked")
        LambdaQueryWrapper<ExamPost> mockWrapper = mock(LambdaQueryWrapper.class);
        when(examPostService.lambdaQuery()).thenReturn(mockWrapper);
        when(mockWrapper.eq(any(), any())).thenReturn(mockWrapper);
        when(mockWrapper.like(any(), any())).thenReturn(mockWrapper);
        when(mockWrapper.list()).thenReturn(result);
    }

    private void mockRateQuery(List<ExamPassRate> result) {
        @SuppressWarnings("unchecked")
        LambdaQueryWrapper<ExamPassRate> mockWrapper = mock(LambdaQueryWrapper.class);
        when(examPassRateService.lambdaQuery()).thenReturn(mockWrapper);
        when(mockWrapper.eq(any(), any())).thenReturn(mockWrapper);
        when(mockWrapper.orderByAsc(any())).thenReturn(mockWrapper);
        when(mockWrapper.list()).thenReturn(result);
    }

    @Test
    @DisplayName("测试获取岗位列表 - 无过滤条件")
    void testList_NoFilter() {
        List<ExamPost> posts = new ArrayList<>();
        posts.add(mockPost);
        
        mockPostQuery(posts);
        
        var result = examPostController.list(null, null, null, null, null);
        
        assertTrue(result.getCode() == 200);
        assertNotNull(result.getData());
    }

    @Test
    @DisplayName("测试获取岗位列表 - 带过滤条件")
    void testList_WithFilter() {
        List<ExamPost> posts = new ArrayList<>();
        posts.add(mockPost);
        
        mockPostQuery(posts);
        
        var result = examPostController.list("公务员", "测试", "本科", "北京市", 0);
        
        assertTrue(result.getCode() == 200);
        assertNotNull(result.getData());
    }

    @Test
    @DisplayName("测试获取岗位详情 - 岗位存在")
    void testDetail_PostExists() {
        when(examPostService.getById(1L)).thenReturn(mockPost);
        
        var result = examPostController.detail(1L);
        
        assertTrue(result.getCode() == 200);
        assertEquals("测试岗位", result.getData().getTitle());
    }

    @Test
    @DisplayName("测试获取岗位详情 - 岗位不存在")
    void testDetail_PostNotExists() {
        when(examPostService.getById(999L)).thenReturn(null);
        
        var result = examPostController.detail(999L);
        
        assertTrue(result.getCode() == 404);
        assertEquals("岗位不存在", result.getMsg());
    }

    @Test
    @DisplayName("测试获取岗位详情 - id为空")
    void testDetail_NullId() {
        when(examPostService.getById(null)).thenReturn(null);
        
        var result = examPostController.detail(null);
        
        assertTrue(result.getCode() == 404);
    }

    @Test
    @DisplayName("测试获取上岸率趋势")
    void testGetPassRateTrend() {
        List<ExamPassRate> rates = new ArrayList<>();
        rates.add(mockRate);
        
        mockRateQuery(rates);
        
        var result = examPostController.getPassRateTrend(1L);
        
        assertTrue(result.getCode() == 200);
        assertNotNull(result.getData());
    }

    @Test
    @DisplayName("测试获取上岸率趋势 - postId为空")
    void testGetPassRateTrend_NullPostId() {
        mockRateQuery(new ArrayList<>());
        
        var result = examPostController.getPassRateTrend(null);
        
        assertTrue(result.getCode() == 200);
        assertNotNull(result.getData());
    }

    @Test
    @DisplayName("测试岗位推荐")
    void testRecommend() {
        Map<String, List<ExamPost>> recommendMap = new HashMap<>();
        List<ExamPost> exactList = new ArrayList<>();
        exactList.add(mockPost);
        recommendMap.put("exactRecommend", exactList);
        
        when(recommendService.recommend(1L)).thenReturn(recommendMap);
        
        var result = examPostController.recommend(1L);
        
        assertTrue(result.getCode() == 200);
        assertNotNull(result.getData());
        assertTrue(result.getData().containsKey("exactRecommend"));
    }

    @Test
    @DisplayName("测试岗位推荐 - 服务异常")
    void testRecommend_ServiceError() {
        when(recommendService.recommend(1L)).thenThrow(new RuntimeException("服务异常"));
        
        var result = examPostController.recommend(1L);
        
        assertTrue(result.getCode() == 500);
        assertEquals("推荐服务暂时不可用，请稍后重试", result.getMsg());
    }

    @Test
    @DisplayName("测试岗位推荐 - userId为空")
    void testRecommend_NullUserId() {
        when(recommendService.recommend(null)).thenReturn(new HashMap<>());
        
        var result = examPostController.recommend(null);
        
        assertTrue(result.getCode() == 200);
        assertNotNull(result.getData());
    }

    @Test
    @DisplayName("测试上岸难度预测")
    void testPredict() {
        Map<String, Object> predictResult = new HashMap<>();
        predictResult.put("predictYear", 2024);
        predictResult.put("predictValue", 0.30);
        predictResult.put("trend", "上升");
        
        when(predictService.predict(1L)).thenReturn(predictResult);
        
        var result = examPostController.predict(1L);
        
        assertTrue(result.getCode() == 200);
        assertEquals(2024, result.getData().get("predictYear"));
        assertEquals(0.30, result.getData().get("predictValue"));
        assertEquals("上升", result.getData().get("trend"));
    }

    @Test
    @DisplayName("测试上岸难度预测 - postId为空")
    void testPredict_NullPostId() {
        Map<String, Object> predictResult = new HashMap<>();
        predictResult.put("trend", "数据不足，无法预测");
        
        when(predictService.predict(null)).thenReturn(predictResult);
        
        var result = examPostController.predict(null);
        
        assertTrue(result.getCode() == 200);
        assertEquals("数据不足，无法预测", result.getData().get("trend"));
    }

    @Test
    @DisplayName("测试岗位统计")
    void testStatistics() {
        List<ExamPost> posts = new ArrayList<>();
        posts.add(mockPost);
        
        when(examPostService.count()).thenReturn(1L);
        when(examPostService.list()).thenReturn(posts);
        
        var result = examPostController.statistics();
        
        assertTrue(result.getCode() == 200);
        assertNotNull(result.getData());
        assertEquals(1L, result.getData().get("totalPosts"));
    }

    @Test
    @DisplayName("测试岗位统计 - 空数据")
    void testStatistics_EmptyData() {
        when(examPostService.count()).thenReturn(0L);
        when(examPostService.list()).thenReturn(new ArrayList<>());
        
        var result = examPostController.statistics();
        
        assertTrue(result.getCode() == 200);
        assertNotNull(result.getData());
        assertEquals(0L, result.getData().get("totalPosts"));
    }
}