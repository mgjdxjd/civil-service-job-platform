package com.graduation.exam.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.graduation.exam.entity.ExamPassRate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * 上岸难度预测服务单元测试
 */
@ExtendWith(MockitoExtension.class)
class PredictServiceTest {

    @Mock
    private ExamPassRateService examPassRateService;

    @InjectMocks
    private PredictService predictService;

    private void mockPassRateQuery(List<ExamPassRate> result) {
        @SuppressWarnings("unchecked")
        LambdaQueryWrapper<ExamPassRate> mockWrapper = mock(LambdaQueryWrapper.class);
        when(examPassRateService.lambdaQuery()).thenReturn(mockWrapper);
        when(mockWrapper.eq(any(), any())).thenReturn(mockWrapper);
        when(mockWrapper.orderByAsc(any())).thenReturn(mockWrapper);
        when(mockWrapper.list()).thenReturn(result);
    }

    @Test
    @DisplayName("测试数据不足时的预测 - 无数据")
    void testPredict_NoData() {
        mockPassRateQuery(new ArrayList<>());
        
        Map<String, Object> result = predictService.predict(1L);
        
        assertNull(result.get("predictValue"));
        assertEquals("数据不足，无法预测", result.get("trend"));
    }

    @Test
    @DisplayName("测试数据不足时的预测 - 只有一条数据")
    void testPredict_OnlyOneData() {
        List<ExamPassRate> rates = new ArrayList<>();
        ExamPassRate rate = new ExamPassRate();
        rate.setExamYear(2023);
        rate.setPassRate(0.25);
        rates.add(rate);
        
        mockPassRateQuery(rates);
        
        Map<String, Object> result = predictService.predict(1L);
        
        assertEquals(0.25, result.get("predictValue"));
        assertEquals("数据不足，无法预测", result.get("trend"));
    }

    @Test
    @DisplayName("测试上升趋势预测")
    void testPredict_UpwardTrend() {
        List<ExamPassRate> rates = new ArrayList<>();
        
        ExamPassRate rate2021 = new ExamPassRate();
        rate2021.setExamYear(2021);
        rate2021.setPassRate(0.20);
        
        ExamPassRate rate2022 = new ExamPassRate();
        rate2022.setExamYear(2022);
        rate2022.setPassRate(0.25);
        
        ExamPassRate rate2023 = new ExamPassRate();
        rate2023.setExamYear(2023);
        rate2023.setPassRate(0.30);
        
        rates.add(rate2021);
        rates.add(rate2022);
        rates.add(rate2023);
        
        mockPassRateQuery(rates);
        
        Map<String, Object> result = predictService.predict(1L);
        
        assertEquals("上升", result.get("trend"));
        assertEquals(2024, result.get("predictYear"));
        
        Double predicted = (Double) result.get("predictValue");
        assertTrue(predicted > 0.30 && predicted <= 1.0);
    }

    @Test
    @DisplayName("测试下降趋势预测")
    void testPredict_DownwardTrend() {
        List<ExamPassRate> rates = new ArrayList<>();
        
        ExamPassRate rate2021 = new ExamPassRate();
        rate2021.setExamYear(2021);
        rate2021.setPassRate(0.35);
        
        ExamPassRate rate2022 = new ExamPassRate();
        rate2022.setExamYear(2022);
        rate2022.setPassRate(0.30);
        
        ExamPassRate rate2023 = new ExamPassRate();
        rate2023.setExamYear(2023);
        rate2023.setPassRate(0.25);
        
        rates.add(rate2021);
        rates.add(rate2022);
        rates.add(rate2023);
        
        mockPassRateQuery(rates);
        
        Map<String, Object> result = predictService.predict(1L);
        
        assertEquals("下降", result.get("trend"));
        
        Double predicted = (Double) result.get("predictValue");
        assertTrue(predicted < 0.25 && predicted >= 0.0);
    }

    @Test
    @DisplayName("测试平稳趋势预测")
    void testPredict_StableTrend() {
        List<ExamPassRate> rates = new ArrayList<>();
        
        ExamPassRate rate2021 = new ExamPassRate();
        rate2021.setExamYear(2021);
        rate2021.setPassRate(0.28);
        
        ExamPassRate rate2022 = new ExamPassRate();
        rate2022.setExamYear(2022);
        rate2022.setPassRate(0.29);
        
        ExamPassRate rate2023 = new ExamPassRate();
        rate2023.setExamYear(2023);
        rate2023.setPassRate(0.27);
        
        rates.add(rate2021);
        rates.add(rate2022);
        rates.add(rate2023);
        
        mockPassRateQuery(rates);
        
        Map<String, Object> result = predictService.predict(1L);
        
        assertEquals("平稳", result.get("trend"));
    }

    @Test
    @DisplayName("测试预测值边界处理 - 上限1.0")
    void testPredict_UpperBound() {
        List<ExamPassRate> rates = new ArrayList<>();
        
        ExamPassRate rate2021 = new ExamPassRate();
        rate2021.setExamYear(2021);
        rate2021.setPassRate(0.80);
        
        ExamPassRate rate2022 = new ExamPassRate();
        rate2022.setExamYear(2022);
        rate2022.setPassRate(0.90);
        
        rates.add(rate2021);
        rates.add(rate2022);
        
        mockPassRateQuery(rates);
        
        Map<String, Object> result = predictService.predict(1L);
        
        Double predicted = (Double) result.get("predictValue");
        assertEquals(1.0, predicted);
    }

    @Test
    @DisplayName("测试预测值边界处理 - 下限0.0")
    void testPredict_LowerBound() {
        List<ExamPassRate> rates = new ArrayList<>();
        
        ExamPassRate rate2021 = new ExamPassRate();
        rate2021.setExamYear(2021);
        rate2021.setPassRate(0.10);
        
        ExamPassRate rate2022 = new ExamPassRate();
        rate2022.setExamYear(2022);
        rate2022.setPassRate(0.05);
        
        rates.add(rate2021);
        rates.add(rate2022);
        
        mockPassRateQuery(rates);
        
        Map<String, Object> result = predictService.predict(1L);
        
        Double predicted = (Double) result.get("predictValue");
        assertEquals(0.0, predicted);
    }

    @Test
    @DisplayName("测试返回结果包含历史数据")
    void testPredict_HistoryData() {
        List<ExamPassRate> rates = new ArrayList<>();
        
        ExamPassRate rate2022 = new ExamPassRate();
        rate2022.setExamYear(2022);
        rate2022.setPassRate(0.25);
        
        ExamPassRate rate2023 = new ExamPassRate();
        rate2023.setExamYear(2023);
        rate2023.setPassRate(0.30);
        
        rates.add(rate2022);
        rates.add(rate2023);
        
        mockPassRateQuery(rates);
        
        Map<String, Object> result = predictService.predict(1L);
        
        assertNotNull(result.get("history"));
        @SuppressWarnings("unchecked")
        List<ExamPassRate> history = (List<ExamPassRate>) result.get("history");
        assertEquals(2, history.size());
    }

    @Test
    @DisplayName("测试postId为空")
    void testPredict_NullPostId() {
        mockPassRateQuery(new ArrayList<>());
        
        Map<String, Object> result = predictService.predict(null);
        
        assertNotNull(result);
        assertNotNull(result.get("history"));
    }

    @Test
    @DisplayName("测试数据中passRate为空")
    void testPredict_NullPassRate() {
        List<ExamPassRate> rates = new ArrayList<>();
        
        ExamPassRate rate2022 = new ExamPassRate();
        rate2022.setExamYear(2022);
        rate2022.setPassRate(null);
        
        ExamPassRate rate2023 = new ExamPassRate();
        rate2023.setExamYear(2023);
        rate2023.setPassRate(0.30);
        
        rates.add(rate2022);
        rates.add(rate2023);
        
        mockPassRateQuery(rates);
        
        Map<String, Object> result = predictService.predict(1L);
        
        assertNotNull(result);
    }

    @Test
    @DisplayName("测试线性回归除零异常处理")
    void testPredict_DivisionByZero() {
        List<ExamPassRate> rates = new ArrayList<>();
        
        ExamPassRate rate1 = new ExamPassRate();
        rate1.setExamYear(2023);
        rate1.setPassRate(0.25);
        
        ExamPassRate rate2 = new ExamPassRate();
        rate2.setExamYear(2023);
        rate2.setPassRate(0.30);
        
        rates.add(rate1);
        rates.add(rate2);
        
        mockPassRateQuery(rates);
        
        Map<String, Object> result = predictService.predict(1L);
        
        assertNotNull(result);
    }
}