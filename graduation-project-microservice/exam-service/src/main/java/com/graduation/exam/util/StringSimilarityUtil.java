package com.graduation.exam.util;

/**
 * 字符串相似度计算工具类
 * 用于专业名称的模糊匹配
 */
public class StringSimilarityUtil {

    /**
     * 计算两个字符串的编辑距离（Levenshtein Distance）
     */
    public static int levenshteinDistance(String s1, String s2) {
        if (s1 == null) return s2 == null ? 0 : s2.length();
        if (s2 == null) return s1.length();
        
        int[][] dp = new int[s1.length() + 1][s2.length() + 1];
        
        for (int i = 0; i <= s1.length(); i++) {
            dp[i][0] = i;
        }
        for (int j = 0; j <= s2.length(); j++) {
            dp[0][j] = j;
        }
        
        for (int i = 1; i <= s1.length(); i++) {
            for (int j = 1; j <= s2.length(); j++) {
                if (s1.charAt(i - 1) == s2.charAt(j - 1)) {
                    dp[i][j] = dp[i - 1][j - 1];
                } else {
                    dp[i][j] = Math.min(Math.min(dp[i - 1][j], dp[i][j - 1]), dp[i - 1][j - 1]) + 1;
                }
            }
        }
        
        return dp[s1.length()][s2.length()];
    }

    /**
     * 计算两个字符串的相似度 (0-1之间)
     */
    public static double calculateSimilarity(String s1, String s2) {
        if (s1 == null || s2 == null) return 0.0;
        if (s1.equals(s2)) return 1.0;
        
        int distance = levenshteinDistance(s1, s2);
        int maxLen = Math.max(s1.length(), s2.length());
        
        return maxLen == 0 ? 1.0 : 1.0 - (double) distance / maxLen;
    }

    /**
     * 计算 Jaccard 相似度（基于字符集合）
     */
    public static double jaccardSimilarity(String s1, String s2) {
        if (s1 == null || s2 == null) return 0.0;
        if (s1.equals(s2)) return 1.0;
        
        java.util.Set<String> set1 = new java.util.HashSet<>();
        java.util.Set<String> set2 = new java.util.HashSet<>();
        
        // 将字符串分成字符集合
        for (char c : s1.toCharArray()) {
            set1.add(String.valueOf(c));
        }
        for (char c : s2.toCharArray()) {
            set2.add(String.valueOf(c));
        }
        
        // 计算交集和并集
        java.util.Set<String> intersection = new java.util.HashSet<>(set1);
        intersection.retainAll(set2);
        
        java.util.Set<String> union = new java.util.HashSet<>(set1);
        union.addAll(set2);
        
        return union.isEmpty() ? 0.0 : (double) intersection.size() / union.size();
    }

    /**
     * 检查是否包含关系
     */
    public static boolean containsRelation(String s1, String s2) {
        if (s1 == null || s2 == null) return false;
        return s1.contains(s2) || s2.contains(s1);
    }
}
