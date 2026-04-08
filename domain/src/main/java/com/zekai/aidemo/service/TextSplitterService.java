package com.zekai.aidemo.service;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class TextSplitterService {

    private static final int CHUNK_SIZE = 1000;      // 增大每个块的大小到1000字符
    private static final int CHUNK_OVERLAP = 100;    // 重叠大小100字符

    /**
     * 优化后的文本分割
     */
    public List<String> splitText(String text) {
        List<String> chunks = new ArrayList<>();

        if (text == null || text.isEmpty()) {
            return chunks;
        }

        // 限制最大块数，避免过多
        int maxChunks = 500;

        int start = 0;
        int chunkCount = 0;

        while (start < text.length() && chunkCount < maxChunks) {
            int end = Math.min(start + CHUNK_SIZE, text.length());

            // 尽量在句子边界切割
            if (end < text.length()) {
                int splitPoint = findBestSplitPoint(text, start, end);
                if (splitPoint > start) {
                    end = splitPoint;
                }
            }

            String chunk = text.substring(start, end);
            if (!chunk.trim().isEmpty()) {
                chunks.add(chunk.trim());
                chunkCount++;
            }

            // 下一个块的起始位置
            start = end - CHUNK_OVERLAP;
            if (start <= 0 || start >= text.length()) {
                break;
            }

            // 防止无限循环
            if (start >= end) {
                start = end;
            }
        }

        System.out.println("文本分割完成，共 " + chunks.size() + " 个块");
        return chunks;
    }

    /**
     * 找到最佳分割点
     */
    private int findBestSplitPoint(String text, int start, int end) {
        // 优先寻找句号
        int lastPeriod = text.lastIndexOf("。", end);
        if (lastPeriod > start) {
            return lastPeriod + 1;
        }

        // 其次寻找换行符
        int lastNewLine = text.lastIndexOf("\n", end);
        if (lastNewLine > start) {
            return lastNewLine + 1;
        }

        // 再次寻找空格
        int lastSpace = text.lastIndexOf(" ", end);
        if (lastSpace > start) {
            return lastSpace + 1;
        }

        return end;
    }
}