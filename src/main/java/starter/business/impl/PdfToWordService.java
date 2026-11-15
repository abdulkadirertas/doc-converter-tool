package starter.business.impl;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.encryption.InvalidPasswordException;
import starter.dto.FileRequestDTO;
import org.springframework.stereotype.Service;
import starter.exception.BaseException;
import starter.exception.ErrorMessage;
import starter.exception.MessageType;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;


@Service("pdfToWordService")
public class PdfToWordService {


    /**
     * Converts pdf file into word file
     * @param fileDTO File dto object
     * @return byte array of the output source
     * @throws BaseException
     * 1- If the file is null or empty
     * 2- If the pdf file is encrypted
     * 3- If the file is corrupted
     * 4- If python script failed
     * 5- If the conversion failed
     * 6- If the conversion was interrupted
     */
    public byte[] run(FileRequestDTO fileDTO) {
        if(fileDTO == null || fileDTO.getFile() == null ||  fileDTO.getFile().isEmpty()){
            //1
            throw new BaseException(new ErrorMessage(MessageType.FILE_IS_EMPTY, "PDF file cannot be null or empty."));
        }

        File tempPdf = null;
        File tempDocx = null;
        try {

            // Write the multipart file into disk as temporary pdf file
            tempPdf = File.createTempFile("input_", ".pdf");
            tempDocx = File.createTempFile("output_", ".docx");
            fileDTO.getFile().transferTo(tempPdf);

            //To check whether the pdf is encrypted or corrupted
            try(PDDocument ignored = Loader.loadPDF(tempPdf)){}
            catch (InvalidPasswordException e){
                //2
                throw new BaseException(new ErrorMessage(MessageType.PDF_IS_ENCRYPTED, e.getMessage()));

            }catch (IOException e){
                //3
                throw new BaseException(new ErrorMessage(MessageType.PDF_CORRUPTED, e.getMessage()));
            }

            // Run python process
            ProcessBuilder processBuilder = new ProcessBuilder(
                    "python", "src/main/resources/scripts/pdf_converter.py",
                    tempPdf.getAbsolutePath(),
                    tempDocx.getAbsolutePath()
            );
            processBuilder.redirectErrorStream(true); // merge stderr and stdout

            Process process = processBuilder.start();

            //Buffer may overflow. Read the output and prevent deadlock
            String scriptOutput;
            try (var reader = new java.io.BufferedReader(new java.io.InputStreamReader(process.getInputStream()))) {
                scriptOutput = reader.lines().collect(java.util.stream.Collectors.joining("\n"));
            }

            int exitCode = process.waitFor();

            if (exitCode != 0) {
                //4
                throw new BaseException(new ErrorMessage(MessageType.PDF_CONVERSION_FAILED, "Python script failed with exit code: " + exitCode + " | Output: " + scriptOutput));
            }

            // Read the docx file as byte array and return it.
            return Files.readAllBytes(tempDocx.toPath());

        }catch (IOException e) {

            //5
            throw new BaseException(new ErrorMessage(MessageType.PDF_CONVERSION_FAILED, e.getMessage()));
        }catch (InterruptedException e){
            Thread.currentThread().interrupt();
            //6
            throw new BaseException(new ErrorMessage(MessageType.PDF_CONVERSION_FAILED, "Conversion process was interrupted."));

        } finally {
            // Remove temporary files
            if (tempPdf != null && tempPdf.exists()) tempPdf.delete();
            if (tempDocx != null && tempDocx.exists()) tempDocx.delete();
        }
    }
}
