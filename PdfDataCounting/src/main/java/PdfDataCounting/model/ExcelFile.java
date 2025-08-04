	package PdfDataCounting.model;
	
	import jakarta.persistence.Entity;
	import jakarta.persistence.GeneratedValue;
	import jakarta.persistence.GenerationType;
	import jakarta.persistence.Id;
	import jakarta.persistence.Lob;
	import jakarta.persistence.Table;
	
	@Entity
	@Table(name = "excel_file")
	public class ExcelFile {
	    @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Long id;
	
	    private String fileName;
	
	    @Lob
	    private byte[] data;
	
	    public ExcelFile() {}
	
	    public ExcelFile(String fileName, byte[] data) {
	        this.fileName = fileName;
	        this.data = data;
	    }
	
		public Long getId() {
			return id;
		}
	
		public void setId(Long id) {
			this.id = id;
		}
	
		public String getFileName() {
			return fileName;
		}
	
		public void setFileName(String fileName) {
			this.fileName = fileName;
		}
	
		public byte[] getData() {
			return data;
		}
	
		public void setData(byte[] data) {
			this.data = data;
		}
	
	    
	}
	 
