package starter;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;



@SpringBootApplication(scanBasePackages = "starter")
public class PdfConverterApplication {

	public static void main(String[] args) {

		SpringApplication.run(PdfConverterApplication.class, args);
	}


}
