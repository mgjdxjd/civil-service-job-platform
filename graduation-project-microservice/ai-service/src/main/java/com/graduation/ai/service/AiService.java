// AI核心服务类：实现岗位解读、报考规划、智能问答、匹配度分析等AI功能的核心业务逻辑
package com.graduation.ai.service;

import com.graduation.ai.entity.AiChatHistory;
import com.graduation.ai.util.AiApiUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AiService {

    @Autowired
    private AiApiUtil aiApiUtil;

    @Autowired
    private AiChatHistoryService chatHistoryService;

    /**
     * AI 岗位解读
     */
    public String analyzePost(String postName, String major, String education,
                              String passRate, String admissionRate) {
        String prompt = String.format(
                "你是专业公职考试报考指导老师。请对以下岗位从“报考难度、适配专业、竞争情况、备考重点、职业发展”五方面，" +
                        "进行专业、简洁、准确的解读。不要虚构任何信息，不确定的地方请说明“暂无数据”。\n\n" +
                        "岗位名称：%s\n专业要求：%s\n学历要求：%s\n上岸率：%s\n报录比：%s",
                postName, major, education, passRate, admissionRate
        );
        return aiApiUtil.sendRequest(prompt);
    }

    /**
     * AI 个性化报考规划生成
     */
    public String generatePlan(String major, String education, String graduate,
                               String area, String examType) {
        String prompt = String.format(
                "你是一位资深的公职考试规划师。请根据以下用户信息，生成一份完整、务实、可执行的公职考试报考规划。" +
                        "规划应包括：可报岗位方向、选择优先级、时间安排、备考策略、避坑指南。" +
                        "语言要专业严谨，贴合官方政策，不要虚构任何信息。\n\n" +
                        "用户专业：%s\n学历：%s\n是否应届：%s\n意向地区：%s\n目标考试类型：%s",
                major, education, graduate, area, examType
        );
        return aiApiUtil.sendRequest(prompt);
    }

    /**
     * AI 智能问答
     */
    public String chat(String question) {
        String prompt = String.format(
                "你是公职考试专业顾问，仅回答公务员、事业单位、三支一扶相关的报考、政策、备考问题。" +
                        "回答要准确、简洁、合规，不虚构政策，不提供错误引导。\n\n" +
                        "用户问题：%s",
                question
        );
        return aiApiUtil.sendRequest(prompt);
    }

    /**
     * AI 岗位匹配度分析
     */
    public String analyzeMatch(String userMajor, String userEducation, Integer userIsFresh,
                               String postMajor, String postEducation, Integer postFreshRequire,
                               String competitionLevel) {
        String freshStatus = userIsFresh == 1 ? "是" : "否";
        String postFreshStatus = postFreshRequire == 1 ? "要求应届" : "不限制";
        String prompt = String.format(
                "你是专业公职考试报考指导专家。请对用户与岗位的匹配度进行全面分析。\n\n" +
                        "用户信息：\n" +
                        "- 专业：%s\n" +
                        "- 学历：%s\n" +
                        "- 应届生：%s\n\n" +
                        "岗位要求：\n" +
                        "- 专业要求：%s\n" +
                        "- 学历要求：%s\n" +
                        "- 应届要求：%s\n" +
                        "- 竞争程度：%s\n\n" +
                        "请从以下维度进行分析：\n" +
                        "1. 专业匹配度（完全匹配/大类匹配/不匹配）\n" +
                        "2. 学历匹配度\n" +
                        "3. 身份条件匹配度\n" +
                        "4. 竞争分析\n" +
                        "5. 综合建议\n",
                userMajor, userEducation, freshStatus,
                postMajor, postEducation, postFreshStatus,
                competitionLevel
        );
        return aiApiUtil.sendRequest(prompt);
    }

    /**
     * AI 岗位对比分析
     */
    public String analyzePostComparison(String postsJson) {
        String prompt = String.format(
                "你是专业公职考试报考指导专家。请对以下多个岗位进行对比分析，帮助用户做出最优选择。\n\n" +
                        "岗位信息：\n%s\n\n" +
                        "请从以下维度进行对比分析：\n" +
                        "1. 竞争比分析：对比各岗位的竞争程度，指出哪个岗位竞争相对较小\n" +
                        "2. 招录人数分析：哪个岗位招录人数更多，上岸机会更大\n" +
                        "3. 专业要求分析：专业限制是否严格，是否容易审核通过\n" +
                        "4. 学历要求分析：学历门槛高低\n" +
                        "5. 地区优势分析：工作地点的优势和劣势\n" +
                        "6. 综合推荐：给出报考建议和优先级排序\n\n" +
                        "请用简洁明了的语言，分条列出分析结果。",
                postsJson
        );
        return aiApiUtil.sendRequest(prompt);
    }

    /**
     * AI 备考建议生成
     */
    public String suggestPreparation(String examType, String userMajor, Integer monthsLeft) {
        String prompt = String.format(
                "你是一位资深公职考试备考指导专家。请根据以下信息生成一份详细的备考建议。\n\n" +
                        "考试类型：%s\n" +
                        "用户专业：%s\n" +
                        "距离考试：%d个月\n\n" +
                        "请包含以下内容：\n" +
                        "1. 备考阶段划分（基础阶段、强化阶段、冲刺阶段）\n" +
                        "2. 每个阶段的学习重点和时间分配\n" +
                        "3. 针对该考试类型的备考策略\n" +
                        "4. 推荐的备考资源和方法\n" +
                        "5. 常见备考误区和注意事项\n" +
                        "6. 心态调整和应试技巧\n\n" +
                        "请给出实用、可执行的建议，语言简洁明了。",
                examType, userMajor, monthsLeft
        );
        return aiApiUtil.sendRequest(prompt);
    }

    /**
     * 保存对话记录
     */
    public void saveHistory(Long userId, String prompt, String answer, String chatType) {
        AiChatHistory history = new AiChatHistory();
        history.setUserId(userId);
        history.setPrompt(prompt);
        history.setAnswer(answer);
        history.setChatType(chatType);
        chatHistoryService.save(history);
    }
}
