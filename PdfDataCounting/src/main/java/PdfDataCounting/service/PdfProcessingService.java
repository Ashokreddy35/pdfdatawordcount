package PdfDataCounting.service;

import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import PdfDataCounting.model.ExcelFile;
import PdfDataCounting.model.WordCountEntry;
import PdfDataCounting.repository.ExcelFileRepository;
import PdfDataCounting.repository.WordCountEntryRepository;

@Service
public class PdfProcessingService {

    @Autowired
    private ExcelFileRepository excelFileRepository;

    @Autowired
    private WordCountEntryRepository wordCountRepository;

    private String extractTextFromPdf(InputStream inputStream) throws IOException {
        try (PDDocument document = PDDocument.load(inputStream)) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document);
        }
    }

    private Map<String, Integer> countWordsFromInputStream(InputStream inputStream) throws IOException {
        Map<String, Integer> wordCount = new HashMap<>();
        String text = extractTextFromPdf(inputStream);
        String[] words = text.split("\\W+");

        for (String word : words) {
            word = word.replaceAll("^[^a-zA-Z0-9]+|[^a-zA-Z0-9]+$", "");
            if (!word.isBlank()) {
                word = word.toLowerCase();
                wordCount.put(word, wordCount.getOrDefault(word, 0) + 1);
            }
        }
        return wordCount;
    }

    public Map<String, Integer> countWordsFromPdf(MultipartFile pdfFile) throws IOException {
        return countWordsFromInputStream(pdfFile.getInputStream());
    }

    public void saveWordCountEntries(Map<String, Integer> wordCount, String filename) {
        List<WordCountEntry> entries = wordCount.entrySet().stream()
            .map(e -> new WordCountEntry(e.getKey(), e.getValue(), filename))
            .collect(Collectors.toList());

        wordCountRepository.saveAll(entries);
    }

    public ExcelFile saveExcel(MultipartFile pdfFile) throws IOException {
        Map<String, Integer> wordCount = countWordsFromInputStream(pdfFile.getInputStream());

        try (ByteArrayOutputStream out = new ByteArrayOutputStream();
             Workbook workbook = new XSSFWorkbook()) {

            Sheet sheet = workbook.createSheet("Word Count");
            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("Word");
            header.createCell(1).setCellValue("Count");

            int rowNum = 1;
            for (Map.Entry<String, Integer> entry : wordCount.entrySet()) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(entry.getKey());
                row.createCell(1).setCellValue(entry.getValue());
            }

            workbook.write(out);

            ExcelFile excelFile = new ExcelFile();
            excelFile.setFileName(pdfFile.getOriginalFilename().replace(".pdf", ".xlsx"));
            excelFile.setData(out.toByteArray());

            return excelFileRepository.save(excelFile);
        }
    }

    public Optional<ExcelFile> getFileById(Long id) {
        return excelFileRepository.findById(id);
    }

    public List<ExcelFile> getAllFiles() {
        return excelFileRepository.findAll();
    }
}
