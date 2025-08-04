package PdfDataCounting;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class PdfDataCountingApplication {

	public static void main(String[] args) {
		SpringApplication.run(PdfDataCountingApplication.class, args);
		System.out.println("Counting");
	}

}
