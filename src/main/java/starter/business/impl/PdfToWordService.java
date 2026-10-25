package starter.business.impl;

import starter.dto.FileRequestDTO;
import org.springframework.stereotype.Service;
import java.io.File;
import java.nio.file.Files;


@Service("pdfToWordService")
public class PdfToWordService {


    /**
     * Converts pdf file into word file
     * @param fileDTO File dto object
     * @return byte array of the output source
     * @throws RuntimeException
     * 1- If python script failed
     * 2- If the conversion failed
     */
    public byte[] run(FileRequestDTO fileDTO) {
        File tempPdf = null;
        File tempDocx = null;
        try {

            // Write the multipart file into disk as temporary pdf file
            tempPdf = File.createTempFile("input_", ".pdf");
            tempDocx = File.createTempFile("output_", ".docx");
            fileDTO.getFile().transferTo(tempPdf);


            // Run python process
            ProcessBuilder processBuilder = new ProcessBuilder(
                    "python", "src/main/resources/scripts/pdf_converter.py",
                    tempPdf.getAbsolutePath(),
                    tempDocx.getAbsolutePath()
            );

            Process process = processBuilder.start();
            int exitCode = process.waitFor();

            if (exitCode != 0) {
                throw new RuntimeException("Python script failed with exit code: " + exitCode);
            }

            // Read the docx file as byte array and return it.
            return Files.readAllBytes(tempDocx.toPath());

        } catch (Exception e) {
            throw new RuntimeException("pdf2docx conversion failed: " + e.getMessage(), e);
        } finally {
            // Remove temporary files
            if (tempPdf != null && tempPdf.exists()) tempPdf.delete();
            if (tempDocx != null && tempDocx.exists()) tempDocx.delete();
        }
    }
}
