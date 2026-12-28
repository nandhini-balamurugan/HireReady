package com.hireready.ai;

import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;

/**
 * Extracts plain text from uploaded PDF resumes using Apache PDFBox 3.x.
 */
@Slf4j
@Component
public class PdfTextExtractor {

    public String extractText(String filePath) {
        try (PDDocument document = Loader.loadPDF(new File(filePath))) {
            if (document.isEncrypted()) {
                log.warn("Uploaded PDF is encrypted; returning empty text: {}", filePath);
                return "";
            }
            PDFTextStripper stripper = new PDFTextStripper();
            stripper.setSortByPosition(true);
            String text = stripper.getText(document);
            return text == null ? "" : text.trim();
        } catch (IOException ex) {
            log.warn("PDFBox could not extract text from {}: {}", filePath, ex.getMessage());
            return "";
        }
    }
}
