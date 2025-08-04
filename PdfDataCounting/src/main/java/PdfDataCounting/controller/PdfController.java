package PdfDataCounting.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import PdfDataCounting.model.ExcelFile;
import PdfDataCounting.service.PdfProcessingService;

import java.util.*;

@RestController
@RequestMapping("/api/pdf")
public class PdfController {

    @Autowired
    private PdfProcessingService service;

    @PostMapping("/upload")
    public ResponseEntity<Map<String, Object>> uploadAndSaveExcel(@RequestParam("file") MultipartFile file) {
        Map<String, Object> response = new LinkedHashMap<>();

        try {
            if (file.isEmpty() || !file.getOriginalFilename().toLowerCase().endsWith(".pdf")) {
                response.put("error", "Invalid or empty PDF file.");
                return ResponseEntity.badRequest().body(response);
            }

            ExcelFile savedFile = service.saveExcel(file);
            Map<String, Integer> wordCount = service.countWordsFromPdf(file);
            service.saveWordCountEntries(wordCount, file.getOriginalFilename());

            response.put("message", "✅ Excel saved and word counts stored.");
            response.put("fileId", savedFile.getId());
            response.put("fileName", savedFile.getFileName());
            response.put("wordCount", wordCount);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("error", "❌ Error: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @PostMapping("/count")
    public ResponseEntity<Map<String, Object>> countWords(@RequestParam("file") MultipartFile file) {
        Map<String, Object> response = new LinkedHashMap<>();

        try {
            if (file.isEmpty()) {
                response.put("error", "File is empty.");
                return ResponseEntity.badRequest().body(response);
            }

            Map<String, Integer> wordCount = service.countWordsFromPdf(file);
            response.put("fileName", file.getOriginalFilename());
            response.put("wordCount", wordCount);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            response.put("error", "❌ Error: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping("/download/{id}")
    public ResponseEntity<byte[]> downloadExcelFile(@PathVariable Long id) {
        return service.getFileById(id)
            .map(file -> ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + file.getFileName() + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(file.getData()))
            .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND).body(new byte[0])); // Return an empty byte array
    }

    @GetMapping("/all")
    public ResponseEntity<List<Map<String, Object>>> listAllFiles() {
        List<Map<String, Object>> files = new ArrayList<>();
        for (ExcelFile file : service.getAllFiles()) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", file.getId());
            map.put("fileName", file.getFileName());
            files.add(map);
        }
        return ResponseEntity.ok(files);
    }
}
