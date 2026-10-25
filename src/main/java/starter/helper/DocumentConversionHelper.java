package starter.helper;

import org.jodconverter.core.DocumentConverter;
import org.jodconverter.core.document.DocumentFormat;
import org.jodconverter.core.office.OfficeException;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

@Component
public class DocumentConversionHelper {

    private final DocumentConverter documentConverter;

    public DocumentConversionHelper(DocumentConverter documentConverter) {
        this.documentConverter = documentConverter;
    }

    /**
     * Converts a file from the source format to the targeted format using JODConverter.
     * @param file file to be converted
     * @param sourceFormat source (input) format of the file
     * @param outputFormat output format of the file
     * @return byte array of the output stream
     * @throws RuntimeException
     * 1- If an I/O error occurs while reading or writing the file stream
     * 2- If an error occurs while LibreOffice is working
     */
    public byte[] convert(MultipartFile file, DocumentFormat sourceFormat, DocumentFormat outputFormat) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("File cannot be null or empty.");
        }

        try (InputStream inputStream = file.getInputStream();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            documentConverter.convert(inputStream)
                    .as(sourceFormat)
                    .to(outputStream)
                    .as(outputFormat)
                    .execute();

            return outputStream.toByteArray();

        } catch (IOException e) {
            throw new RuntimeException("ERROR occurred while reading or writing the file stream.", e);
        } catch (OfficeException e) {
            throw new RuntimeException("ERROR occurred while LibreOffice was converting the file.", e);
        }
    }
}

