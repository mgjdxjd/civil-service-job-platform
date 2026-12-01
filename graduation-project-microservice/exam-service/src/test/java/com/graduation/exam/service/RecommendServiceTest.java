package com.graduation.exam.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.graduation.exam.entity.ExamPassRate;
import com.graduation.exam.entity.ExamPost;
import com.graduation.exam.entity.UserProfile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * 岗位匹配度分析服务单元测试
 */
@ExtendWith(MockitoExtension.class)
class RecommendServiceTest {

    @Mock
    private ExamPassRateService examPassRateService;

    @InjectMocks
    private RecommendService recommendService;

    private UserProfile mockProfile;
    private ExamPost mockPost;

    @BeforeEach
    void setUp() {
        mockProfile = new UserProfile();
        mockProfile.setMajor("计算机科学与技术");
        mockProfile.setEducation("本科");
        mockProfile.setIsFresh(1);
        mockProfile.setTargetArea("北京市");

        mockPost = new ExamPost();
        mockPost.setId(1L);
        mockPost.setTitle("北京市某区科技局综合管理岗");
        mockPost.setMajorRequire("计算机科学与技术");
        mockPost.setMajorCategory("计算机类");
        mockPost.setEducationRequire("本科");
        mockPost.setFreshRequire(1);
        mockPost.setArea("北京市");
    }

    private void mockPassRateQuery(List<ExamPassRate> result) {
        @SuppressWarnings("unchecked")
        LambdaQueryWrapper<ExamPassRate> mockWrapper = mock(LambdaQueryWrapper.class);
        when(examPassRateService.lambdaQuery()).thenReturn(mockWrapper);
        when(mockWrapper.eq(any(), any())).thenReturn(mockWrapper);
        when(mockWrapper.orderByDesc(any())).thenReturn(mockWrapper);
        when(mockWrapper.list()).thenReturn(result);
    }

    @Test
    @DisplayName("测试专业完全匹配 - 应得50分")
    void testCalculateScore_FullMajorMatch() {
        mockPost.setMajorRequire("计算机科学与技术");
        mockPassRateQuery(new ArrayList<>());
        
        int score = recommendService.calculateScore(mockProfile, mockPost);
        
        assertEquals(90, score);
    }

    @Test
    @DisplayName("测试专业部分匹配(同大类) - 应得30分")
    void testCalculateScore_PartialMajorMatch() {
        mockPost.setMajorRequire("软件工程");
        mockPost.setMajorCategory("计算机类");
        mockPassRateQuery(new ArrayList<>());
        
        int score = recommendService.calculateScore(mockProfile, mockPost);
        
        assertEquals(70, score);
    }

    @Test
    @DisplayName("测试学历不匹配")
    void testCalculateScore_EducationMismatch() {
        mockPost.setEducationRequire("硕士");
        mockPassRateQuery(new ArrayList<>());
        
        int score = recommendService.calculateScore(mockProfile, mockPost);
        
        assertEquals(75, score);
    }

    @Test
    @DisplayName("测试应届状态不匹配")
    void testCalculateScore_FreshMismatch() {
        mockProfile.setIsFresh(0);
        mockPost.setFreshRequire(1);
        mockPassRateQuery(new ArrayList<>());
        
        int score = recommendService.calculateScore(mockProfile, mockPost);
        
        assertEquals(75, score);
    }

    @Test
    @DisplayName("测试地区不匹配")
    void testCalculateScore_AreaMismatch() {
        mockPost.setArea("上海市");
        mockPassRateQuery(new ArrayList<>());
        
        int score = recommendService.calculateScore(mockProfile, mockPost);
        
        assertEquals(80, score);
    }

    @Test
    @DisplayName("测试上岸率加成(≥30%)")
    void testCalculateScore_PassRateBonus() {
        List<ExamPassRate> rates = new ArrayList<>();
        ExamPassRate rate = new ExamPassRate();
        rate.setPassRate(0.35);
        rates.add(rate);
        mockPassRateQuery(rates);
        
        int score = recommendService.calculateScore(mockProfile, mockPost);
        
        assertEquals(100, score);
    }

    @Test
    @DisplayName("测试上岸率不足30%无加成")
    void testCalculateScore_NoPassRateBonus() {
        List<ExamPassRate> rates = new ArrayList<>();
        ExamPassRate rate = new ExamPassRate();
        rate.setPassRate(0.25);
        rates.add(rate);
        mockPassRateQuery(rates);
        
        int score = recommendService.calculateScore(mockProfile, mockPost);
        
        assertEquals(90, score);
    }

    @Test
    @DisplayName("测试空值处理 - profile为空")
    void testCalculateScore_NullProfile() {
        mockPassRateQuery(new ArrayList<>());
        
        int score = recommendService.calculateScore(null, mockPost);
        
        assertEquals(0, score);
    }

    @Test
    @DisplayName("测试空值处理 - post为空")
    void testCalculateScore_NullPost() {
        assertThrows(NullPointerException.class, () -> {
            recommendService.calculateScore(mockProfile, null);
        });
    }

    @Test
    @DisplayName("测试profile部分字段为空")
    void testCalculateScore_ProfilePartialNull() {
        UserProfile partialProfile = new UserProfile();
        partialProfile.setMajor(null);
        partialProfile.setEducation("本科");
        partialProfile.setIsFresh(null);
        partialProfile.setTargetArea("北京市");
        mockPassRateQuery(new ArrayList<>());
        
        int score = recommendService.calculateScore(partialProfile, mockPost);
        
        assertEquals(25, score);
    }

    @Test
    @DisplayName("测试post部分字段为空")
    void testCalculateScore_PostPartialNull() {
        ExamPost partialPost = new ExamPost();
        partialPost.setId(1L);
        partialPost.setMajorRequire(null);
        partialPost.setMajorCategory(null);
        partialPost.setEducationRequire(null);
        partialPost.setFreshRequire(null);
        partialPost.setArea("北京市");
        mockPassRateQuery(new ArrayList<>());
        
        int score = recommendService.calculateScore(mockProfile, partialPost);
        
        assertEquals(10, score);
    }

    @Test
    @DisplayName("测试profile所有字段为空")
    void testCalculateScore_ProfileAllNull() {
        UserProfile emptyProfile = new UserProfile();
        mockPassRateQuery(new ArrayList<>());
        
        int score = recommendService.calculateScore(emptyProfile, mockPost);
        
        assertEquals(0, score);
    }

    @Test
    @DisplayName("测试满分情况")
    void testCalculateScore_FullScore() {
        mockPost.setMajorRequire("计算机科学与技术");
        List<ExamPassRate> rates = new ArrayList<>();
        ExamPassRate rate = new ExamPassRate();
        rate.setPassRate(0.35);
        rates.add(rate);
        mockPassRateQuery(rates);
        
        int score = recommendService.calculateScore(mockProfile, mockPost);
        
        assertEquals(100, score);
    }

    @Test
    @DisplayName("测试零分情况")
    void testCalculateScore_ZeroScore() {
        mockPost.setMajorRequire("机械工程");
        mockPost.setMajorCategory("机械类");
        mockPost.setEducationRequire("博士");
        mockPost.setFreshRequire(1);
        mockPost.setArea("西藏");
        
        UserProfile profile = new UserProfile();
        profile.setMajor("历史学");
        profile.setEducation("大专");
        profile.setIsFresh(0);
        profile.setTargetArea("上海");
        mockPassRateQuery(new ArrayList<>());
        
        int score = recommendService.calculateScore(profile, mockPost);
        
        assertEquals(0, score);
    }

    @Test
    @DisplayName("测试专业大类匹配逻辑")
    void testMajorCategoryMatch() {
        mockPost.setMajorRequire("软件工程");
        mockPost.setMajorCategory("计算机类");
        mockProfile.setMajor("计算机科学");
        mockPassRateQuery(new ArrayList<>());
        
        int score = recommendService.calculateScore(mockProfile, mockPost);
        
        assertTrue(score >= 30);
    }

    @Test
    @DisplayName("测试专业大类不匹配")
    void testMajorCategoryNotMatch() {
        mockPost.setMajorRequire("机械工程");
        mockPost.setMajorCategory("机械类");
        mockProfile.setMajor("计算机科学与技术");
        mockPassRateQuery(new ArrayList<>());
        
        int score = recommendService.calculateScore(mockProfile, mockPost);
        
        assertEquals(25, score);
    }

    @Test
    @DisplayName("测试上岸率为空")
    void testCalculateScore_NullPassRate() {
        List<ExamPassRate> rates = new ArrayList<>();
        ExamPassRate rate = new ExamPassRate();
        rate.setPassRate(null);
        rates.add(rate);
        mockPassRateQuery(rates);
        
        int score = recommendService.calculateScore(mockProfile, mockPost);
        
        assertEquals(90, score);
    }
}