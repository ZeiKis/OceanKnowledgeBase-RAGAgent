package com.zekai.aidemo.service;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

@Service
public class DocumentParserService {

    /**
     * 解析文档提取文本
     */
    public String parseDocument(MultipartFile file) throws Exception {
        String fileName = file.getOriginalFilename();
        String fileType = getFileType(fileName);

        switch (fileType) {
            case "pdf":
                return parsePdf(file);
            case "docx":
                return parseDocx(file);
            case "txt":
                return parseTxt(file);
            default:
                throw new IllegalArgumentException("不支持的文件类型: " + fileType);
        }
    }

    /**
     * 解析 PDF 文件
     */
    private String parsePdf(MultipartFile file) throws Exception {
        // 方法1：直接使用 InputStream（PDFBox 2.x 支持）
        try (InputStream inputStream = file.getInputStream();
             PDDocument document = PDDocument.load(inputStream)) {

            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);
            return cleanText(text);
        } catch (Exception e) {
            // 如果上面的方法失败，尝试保存为临时文件
            return parsePdfWithTempFile(file);
        }
    }

    /**
     * 使用临时文件解析 PDF（兼容性更好）
     */
    private String parsePdfWithTempFile(MultipartFile file) throws Exception {
        File tempFile = null;
        try {
            // 创建临时文件
            tempFile = File.createTempFile("pdf_", ".pdf");
            file.transferTo(tempFile);

            try (PDDocument document = PDDocument.load(tempFile)) {
                PDFTextStripper stripper = new PDFTextStripper();
                String text = stripper.getText(document);
                return cleanText(text);
            }
        } finally {
            // 删除临时文件
            if (tempFile != null && tempFile.exists()) {
                tempFile.delete();
            }
        }
    }

    /**
     * 解析 Word 文件
     */
    private String parseDocx(MultipartFile file) throws Exception {
        try (InputStream inputStream = file.getInputStream();
             XWPFDocument document = new XWPFDocument(inputStream)) {

            StringBuilder text = new StringBuilder();
            for (XWPFParagraph paragraph : document.getParagraphs()) {
                String paragraphText = paragraph.getText();
                if (paragraphText != null && !paragraphText.trim().isEmpty()) {
                    text.append(paragraphText).append("\n");
                }
            }

            // 也读取表格中的内容
            if (document.getTables() != null) {
                document.getTables().forEach(table -> {
                    table.getRows().forEach(row -> {
                        row.getTableCells().forEach(cell -> {
                            cell.getParagraphs().forEach(paragraph -> {
                                String cellText = paragraph.getText();
                                if (cellText != null && !cellText.trim().isEmpty()) {
                                    text.append(cellText).append(" ");
                                }
                            });
                        });
                    });
                });
            }

            return cleanText(text.toString());
        }
    }

    /**
     * 解析 TXT 文件
     */
    private String parseTxt(MultipartFile file) throws Exception {
        try (InputStream inputStream = file.getInputStream()) {
            // 使用 BufferedInputStream 提高性能
            try (BufferedInputStream bis = new BufferedInputStream(inputStream)) {
                byte[] bytes = bis.readAllBytes();
                // 尝试多种编码
                String text = new String(bytes, "UTF-8");
                // 如果 UTF-8 解码后包含乱码，尝试 GBK
                if (text.contains("�")) {
                    text = new String(bytes, "GBK");
                }
                return cleanText(text);
            }
        }
    }

    /**
     * 清理文本
     */
    private String cleanText(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }

        // 去除多余空白行
        text = text.replaceAll("\\r\\n", "\n");
        text = text.replaceAll("\\r", "\n");

        // 合并多个换行符
        text = text.replaceAll("\n{3,}", "\n\n");

        // 去除首尾空白
        text = text.trim();

        // 移除控制字符（除了换行和制表符）
        text = text.replaceAll("[\\x00-\\x08\\x0B\\x0C\\x0E-\\x1F]", "");

        return text;
    }

    /**
     * 获取文件类型
     */
    private String getFileType(String fileName) {
        if (fileName == null || fileName.isEmpty()) {
            return "";
        }
        int lastDot = fileName.lastIndexOf(".");
        if (lastDot == -1) {
            return "";
        }
        return fileName.substring(lastDot + 1).toLowerCase();
    }

    /**
     * 检查文件是否为 PDF
     */
    public boolean isPdf(MultipartFile file) {
        String fileType = getFileType(file.getOriginalFilename());
        return "pdf".equals(fileType);
    }

    /**
     * 检查文件是否为 Word
     */
    public boolean isWord(MultipartFile file) {
        String fileType = getFileType(file.getOriginalFilename());
        return "docx".equals(fileType) || "doc".equals(fileType);
    }

    /**
     * 检查文件是否为文本文件
     */
    public boolean isText(MultipartFile file) {
        String fileType = getFileType(file.getOriginalFilename());
        return "txt".equals(fileType) || "md".equals(fileType);
    }
}