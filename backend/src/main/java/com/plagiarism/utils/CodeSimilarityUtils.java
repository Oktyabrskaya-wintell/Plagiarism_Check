package com.plagiarism.utils;

import java.util.*;

public class CodeSimilarityUtils {
    /**
     * 简化的代码语法树节点
     */
    static class CodeNode {
        String type;
        String value;
        List<CodeNode> children;

        CodeNode(String type, String value) {
            this.type = type;
            this.value = value;
            this.children = new ArrayList<>();
        }

        void addChild(CodeNode child) {
            children.add(child);
        }

        @Override
        public String toString() {
            return "CodeNode{" +
                    "type='" + type + '\'' +
                    ", value='" + value + '\'' +
                    ", children=" + children +
                    '}';
        }
    }

    /**
     * 简化的语法树解析器（实际应用中应使用ANTLR）
     */
    public static CodeNode parseCode(String code, String language) {
        // 简化的解析逻辑，实际应用中应使用ANTLR生成语法树
        CodeNode root = new CodeNode("program", "root");

        // 基于语言类型进行简单解析
        if (language.equalsIgnoreCase("java")) {
            parseJavaCode(code, root);
        } else if (language.equalsIgnoreCase("python")) {
            parsePythonCode(code, root);
        } else {
            // 默认简单解析
            parseGenericCode(code, root);
        }

        return root;
    }

    private static void parseJavaCode(String code, CodeNode parent) {
        // 简化的Java代码解析
        String[] lines = code.split("\n");
        for (String line : lines) {
            if (line.trim().startsWith("class ")) {
                CodeNode classNode = new CodeNode("class", line.trim());
                parent.addChild(classNode);
            } else if (line.trim().startsWith("public ") || line.trim().startsWith("private ") || line.trim().startsWith("protected ")) {
                CodeNode methodNode = new CodeNode("method", line.trim());
                parent.addChild(methodNode);
            } else {
                CodeNode statementNode = new CodeNode("statement", line.trim());
                parent.addChild(statementNode);
            }
        }
    }

    private static void parsePythonCode(String code, CodeNode parent) {
        // 简化的Python代码解析
        String[] lines = code.split("\n");
        for (String line : lines) {
            if (line.trim().startsWith("class ")) {
                CodeNode classNode = new CodeNode("class", line.trim());
                parent.addChild(classNode);
            } else if (line.trim().startsWith("def ")) {
                CodeNode functionNode = new CodeNode("function", line.trim());
                parent.addChild(functionNode);
            } else {
                CodeNode statementNode = new CodeNode("statement", line.trim());
                parent.addChild(statementNode);
            }
        }
    }

    private static void parseGenericCode(String code, CodeNode parent) {
        // 通用代码解析
        String[] lines = code.split("\n");
        for (String line : lines) {
            CodeNode lineNode = new CodeNode("line", line.trim());
            parent.addChild(lineNode);
        }
    }

    /**
     * 计算两个语法树的结构相似度
     */
    public static double calculateStructureSimilarity(CodeNode tree1, CodeNode tree2) {
        // 使用树编辑距离算法
        return 1.0 - (double) treeEditDistance(tree1, tree2) / Math.max(countNodes(tree1), countNodes(tree2));
    }

    private static int treeEditDistance(CodeNode node1, CodeNode node2) {
        if (node1 == null && node2 == null) return 0;
        if (node1 == null) return countNodes(node2);
        if (node2 == null) return countNodes(node1);

        int cost = node1.type.equals(node2.type) ? 0 : 1;

        int minDistance = Integer.MAX_VALUE;
        for (int i = 0; i <= node1.children.size(); i++) {
            for (int j = 0; j <= node2.children.size(); j++) {
                int distance = treeEditDistance(
                    i < node1.children.size() ? node1.children.get(i) : null,
                    j < node2.children.size() ? node2.children.get(j) : null
                ) + (i > 0 ? treeEditDistance(
                    node1.children.get(i-1),
                    j < node2.children.size() ? node2.children.get(j) : null
                ) : 0) + (j > 0 ? treeEditDistance(
                    i < node1.children.size() ? node1.children.get(i) : null,
                    node2.children.get(j-1)
                ) : 0);

                if (distance < minDistance) {
                    minDistance = distance;
                }
            }
        }

        return cost + minDistance;
    }

    private static int countNodes(CodeNode node) {
        if (node == null) return 0;
        int count = 1;
        for (CodeNode child : node.children) {
            count += countNodes(child);
        }
        return count;
    }

    /**
     * 计算代码相似度（结合结构相似度和文本相似度）
     */
    public static double calculateCodeSimilarity(String code1, String code2, String language) {
        // 1. 解析代码生成语法树
        CodeNode tree1 = parseCode(code1, language);
        CodeNode tree2 = parseCode(code2, language);

        // 2. 计算结构相似度
        double structureSimilarity = calculateStructureSimilarity(tree1, tree2);

        // 3. 计算文本相似度（作为补充）
        double textSimilarity = TextSimilarityUtils.calculateTextSimilarity(code1, code2);

        // 4. 综合两种相似度
        return (structureSimilarity * 0.7 + textSimilarity * 0.3);
    }
}