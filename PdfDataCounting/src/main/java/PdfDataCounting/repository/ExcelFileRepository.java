package PdfDataCounting.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import PdfDataCounting.model.ExcelFile;

public interface ExcelFileRepository extends JpaRepository<ExcelFile, Long> {
}

