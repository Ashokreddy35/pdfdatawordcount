package PdfDataCounting.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import PdfDataCounting.model.WordCountEntry;

public interface WordCountEntryRepository extends JpaRepository<WordCountEntry, Long> {

}

