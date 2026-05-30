package com.plagiarism.utils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;

/**
 * 轻量级区块链实现
 */
public class BlockchainUtils {
    /**
     * 区块类
     */
    public static class Block {
        private final String previousHash;
        private final String data;
        private final long timestamp;
        private final int nonce;
        private final String hash;

        public Block(String previousHash, String data, long timestamp, int nonce, String hash) {
            this.previousHash = previousHash;
            this.data = data;
            this.timestamp = timestamp;
            this.nonce = nonce;
            this.hash = hash;
        }

        public String getPreviousHash() { return previousHash; }
        public String getData() { return data; }
        public long getTimestamp() { return timestamp; }
        public int getNonce() { return nonce; }
        public String getHash() { return hash; }

        @Override
        public String toString() {
            return "Block{" +
                    "previousHash='" + previousHash + '\'' +
                    ", data='" + data + '\'' +
                    ", timestamp=" + timestamp +
                    ", nonce=" + nonce +
                    ", hash='" + hash + '\'' +
                    '}';
        }
    }

    /**
     * 简单的区块链实现
     */
    public static class SimpleBlockchain {
        private final List<Block> chain;
        private int difficulty;

        public SimpleBlockchain(int difficulty) {
            this.chain = new ArrayList<>();
            this.difficulty = difficulty;
            // 创建创世区块
            createGenesisBlock();
        }

        private void createGenesisBlock() {
            Block genesis = new Block("0", "Genesis Block", System.currentTimeMillis(), 0, calculateHash("0", "Genesis Block", 0, 0));
            chain.add(genesis);
        }

        /**
         * 添加新区块
         */
        public void addBlock(String data) {
            Block previousBlock = chain.get(chain.size() - 1);
            long timestamp = System.currentTimeMillis();
            int nonce = 0;
            String hash = calculateHash(previousBlock.getHash(), data, timestamp, nonce);

            // 简单的挖矿过程（实际应用中可能需要更复杂的PoW算法）
            while (!hash.substring(0, difficulty).equals("0".repeat(difficulty))) {
                nonce++;
                hash = calculateHash(previousBlock.getHash(), data, timestamp, nonce);
            }

            Block newBlock = new Block(previousBlock.getHash(), data, timestamp, nonce, hash);
            chain.add(newBlock);
        }

        /**
         * 计算区块哈希
         */
        private String calculateHash(String previousHash, String data, long timestamp, int nonce) {
            try {
                MessageDigest digest = MessageDigest.getInstance("SHA-256");
                String input = previousHash + data + timestamp + nonce;
                byte[] hashBytes = digest.digest(input.getBytes());
                StringBuilder hexString = new StringBuilder();
                for (byte b : hashBytes) {
                    String hex = Integer.toHexString(0xff & b);
                    if (hex.length() == 1) hexString.append('0');
                    hexString.append(hex);
                }
                return hexString.toString();
            } catch (NoSuchAlgorithmException e) {
                throw new RuntimeException("Hash calculation failed", e);
            }
        }

        /**
         * 验证区块链完整性
         */
        public boolean isChainValid() {
            for (int i = 1; i < chain.size(); i++) {
                Block currentBlock = chain.get(i);
                Block previousBlock = chain.get(i - 1);

                // 检查当前区块的哈希
                if (!currentBlock.getHash().equals(calculateHash(
                        previousBlock.getHash(), currentBlock.getData(),
                        currentBlock.getTimestamp(), currentBlock.getNonce()))) {
                    return false;
                }

                // 检查前一个区块的哈希
                if (!previousBlock.getHash().equals(chain.get(i - 1).getHash())) {
                    return false;
                }
            }
            return true;
        }

        public List<Block> getChain() {
            return new ArrayList<>(chain);
        }

        public Block getLatestBlock() {
            return chain.get(chain.size() - 1);
        }
    }

    /**
     * 轻量级溯源记录器
     */
    public static class TraceRecorder {
        private final SimpleBlockchain blockchain;

        public TraceRecorder(int difficulty) {
            this.blockchain = new SimpleBlockchain(difficulty);
        }

        /**
         * 记录操作到区块链
         */
        public void recordOperation(String operation, String details) {
            String data = operation + "|" + details;
            blockchain.addBlock(data);
        }

        /**
         * 验证溯源记录
         */
        public boolean verifyTrace(String operation, String details, String expectedHash) {
            // 在实际应用中，这里需要更复杂的验证逻辑
            return blockchain.getLatestBlock().getHash().equals(expectedHash);
        }

        /**
         * 获取完整的溯源链
         */
        public List<Block> getTraceChain() {
            return blockchain.getChain();
        }

        /**
         * 检查区块链完整性
         */
        public boolean isTraceValid() {
            return blockchain.isChainValid();
        }
    }
}