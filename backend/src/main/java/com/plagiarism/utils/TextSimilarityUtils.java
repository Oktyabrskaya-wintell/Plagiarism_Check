package com.plagiarism.utils;

import java.util.*;

public class TextSimilarityUtils {
    /**
     * SimHash算法实现
     */
    public static String simHash(String text) {
        // 1. 分词并计算词频
        Map<String, Integer> wordFreq = new HashMap<>();
        String[] words = text.split("\\s+");
        for (String word : words) {
            wordFreq.put(word, wordFreq.getOrDefault(word, 0) + 1);
        }

        // 2. 创建特征向量
        int[] features = new int[64];
        for (Map.Entry<String, Integer> entry : wordFreq.entrySet()) {
            String word = entry.getKey();
            int freq = entry.getValue();
            // 简单的哈希函数
            int hash = word.hashCode();
            for (int i = 0; i < 64; i++) {
                if ((hash & (1 << i)) != 0) {
                    features[i] += freq;
                } else {
                    features[i] -= freq;
                }
            }
        }

        // 3. 生成SimHash
        StringBuilder simHash = new StringBuilder();
        for (int feature : features) {
            simHash.append(feature > 0 ? "1" : "0");
        }
        return simHash.toString();
    }

    /**
     * 计算两个SimHash的汉明距离
     */
    public static int hammingDistance(String hash1, String hash2) {
        int distance = 0;
        for (int i = 0; i < hash1.length(); i++) {
            if (hash1.charAt(i) != hash2.charAt(i)) {
                distance++;
            }
        }
        return distance;
    }

    /**
     * MinHash算法实现
     */
    public static double minHashSimilarity(String text1, String text2) {
        // 1. 分词
        Set<String> words1 = new HashSet<>(Arrays.asList(text1.split("\\s+")));
        Set<String> words2 = new HashSet<>(Arrays.asList(text2.split("\\s+")));

        // 2. 生成随机哈希函数
        int numHashes = 100;
        int matches = 0;

        for (int i = 0; i < numHashes; i++) {
            int hash1 = randomHash(words1, i);
            int hash2 = randomHash(words2, i);
            if (hash1 == hash2) {
                matches++;
            }
        }

        return (double) matches / numHashes;
    }

    private static int randomHash(Set<String> words, int seed) {
        Random random = new Random(seed);
        int minHash = Integer.MAX_VALUE;
        for (String word : words) {
            int hash = word.hashCode() ^ random.nextInt();
            if (hash < minHash) {
                minHash = hash;
            }
        }
        return minHash;
    }

    /**
     * 文本相似度计算（结合SimHash和MinHash）
     */
    public static double calculateTextSimilarity(String text1, String text2) {
        String simHash1 = simHash(text1);
        String simHash2 = simHash(text2);

        int hammingDist = hammingDistance(simHash1, simHash2);
        double simHashSimilarity = 1.0 - (double) hammingDist / 64;

        double minHashSimilarity = minHashSimilarity(text1, text2);

        // 综合两种算法的结果
        return (simHashSimilarity + minHashSimilarity) / 2.0;
    }
}