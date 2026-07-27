package com.interviewhub.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileInputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

@Service
public class DocumentParserService {
    private static final Logger log = LoggerFactory.getLogger(DocumentParserService.class);

    public List<String> parsePdf(String filePath) {
        try {
            org.apache.pdfbox.pdmodel.PDDocument document = org.apache.pdfbox.Loader.loadPDF(new File(filePath));
            org.apache.pdfbox.text.PDFTextStripper stripper = new org.apache.pdfbox.text.PDFTextStripper();
            String text = stripper.getText(document);
            document.close();
            return chunkText(text);
        } catch (Exception e) {
            log.error("Error parsing PDF: {}", filePath, e);
            throw new RuntimeException("Failed to parse PDF file", e);
        }
    }

    public List<String> parseDocx(String filePath) {
        try {
            org.apache.poi.xwpf.usermodel.XWPFDocument document =
                    new org.apache.poi.xwpf.usermodel.XWPFDocument(new FileInputStream(filePath));
            StringBuilder text = new StringBuilder();
            for (org.apache.poi.xwpf.usermodel.XWPFParagraph paragraph : document.getParagraphs()) {
                text.append(paragraph.getText()).append("\n");
            }
            document.close();
            return chunkText(text.toString());
        } catch (Exception e) {
            log.error("Error parsing DOCX: {}", filePath, e);
            throw new RuntimeException("Failed to parse DOCX file", e);
        }
    }

    public List<String> parseText(String filePath) {
        try {
            String text = new String(Files.readAllBytes(Paths.get(filePath)));
            return chunkText(text);
        } catch (Exception e) {
            log.error("Error parsing text file: {}", filePath, e);
            throw new RuntimeException("Failed to parse text file", e);
        }
    }

    public List<String> parseMarkdown(String filePath) {
        return parseText(filePath);
    }

    private List<String> chunkText(String text) {
        List<String> chunks = new ArrayList<>();
        int chunkSize = 1000;
        int overlap = 100;

        if (text.length() <= chunkSize) {
            chunks.add(text);
            return chunks;
        }

        for (int i = 0; i < text.length(); i += (chunkSize - overlap)) {
            int end = Math.min(i + chunkSize, text.length());
            String chunk = text.substring(i, end).trim();
            if (!chunk.isEmpty()) {
                chunks.add(chunk);
            }
        }

        return chunks;
    }
}
