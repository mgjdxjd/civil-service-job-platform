package com.graduation.exam.service;

import com.graduation.exam.entity.ExamPassRate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class PredictService {

    @Autowired
    private ExamPassRateService examPassRateService;

    /**
     * 简单线性回归预测
     * @param postId 岗位ID
     * @return 包含历史数据、预测值、趋势描述的 Map
     */
    public Map<String, Object> predict(Long postId) {
        // 查询近三年数据（按年份升序）
        List<ExamPassRate> rates = examPassRateService.lambdaQuery()
                .eq(ExamPassRate::getPostId, postId)
                .orderByAsc(ExamPassRate::getExamYear)
                .list();

        Map<String, Object> result = new HashMap<>();
        result.put("history", rates);

        if (rates.size() < 2) {
            result.put("predictValue", rates.isEmpty() ? null : rates.get(0).getPassRate());
            result.put("trend", "数据不足，无法预测");
            return result;
        }

        // 线性回归：y = kx + b
        int n = rates.size();
        double sumX = 0, sumY = 0, sumXY = 0, sumXX = 0;
        int baseYear = rates.get(0).getExamYear(); // 以最小年份为基准，减少数值
        for (ExamPassRate r : rates) {
            double x = r.getExamYear() - baseYear;
            double y = r.getPassRate();
            sumX += x;
            sumY += y;
            sumXY += x * y;
            sumXX += x * x;
        }
        double k = (n * sumXY - sumX * sumY) / (n * sumXX - sumX * sumX);
        double b = (sumY - k * sumX) / n;

        // 预测下一年
        int nextYear = rates.get(rates.size() - 1).getExamYear() + 1;
        double predictedValue = k * (nextYear - baseYear) + b;
        // 限制在合理范围
        if (predictedValue < 0) predictedValue = 0;
        if (predictedValue > 1) predictedValue = 1;

        result.put("predictYear", nextYear);
        result.put("predictValue", Math.round(predictedValue * 10000.0) / 10000.0); // 保留四位小数
        if (k > 0.001) {
            result.put("trend", "上升");
        } else if (k < -0.001) {
            result.put("trend", "下降");
        } else {
            result.put("trend", "平稳");
        }
        return result;
    }
}