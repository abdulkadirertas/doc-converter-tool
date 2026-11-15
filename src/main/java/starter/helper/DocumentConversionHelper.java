package starter.helper;

import org.jodconverter.core.DocumentConverter;
import org.jodconverter.core.document.DefaultDocumentFormatRegistry;
import org.jodconverter.core.document.DocumentFormat;
import org.jodconverter.core.office.OfficeException;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import starter.exception.BaseException;
import starter.exception.ErrorMessage;
import starter.exception.MessageType;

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
     * @throws BaseException
     * 1- If the file is null or empty
     * 2- If the uploaded file is not a valid DOCX archive.
     * 3- If the uploaded DOCX file is corrupted.
     * 4- If an I/O error occurs while reading or writing the file stream
     * 5- If an error occurs while LibreOffice is working because of file type (loading files with extensions different from .docx)
     * 6- If an error occurs while LibreOffice is working
     */
    public byte[] convert(MultipartFile file, DocumentFormat sourceFormat, DocumentFormat outputFormat) {
        if (file == null || file.isEmpty()) {
            //1
            throw new BaseException(new ErrorMessage(MessageType.FILE_IS_EMPTY, "File cannot be null or empty."));
        }

        //check the file format
        if (sourceFormat == DefaultDocumentFormatRegistry.DOCX) {
            try (java.util.zip.ZipInputStream zis = new java.util.zip.ZipInputStream(file.getInputStream())) {
                if (zis.getNextEntry() == null) {
                    //2
                    throw new BaseException(new ErrorMessage(MessageType.INVALID_FILE_FORMAT, "The uploaded file is not a valid DOCX archive."));
                }
            } catch (IOException e) {
                //3
                throw new BaseException(new ErrorMessage(MessageType.INVALID_FILE_FORMAT, "The uploaded DOCX file is corrupted."));
            }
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
            //4
            throw new BaseException(new ErrorMessage(MessageType.DOCX_CONVERSION_FAILED, "ERROR occurred while reading or writing the file stream." + e.getMessage()));
        } catch (OfficeException e) {
            if (e.getMessage() != null && e.getMessage().toLowerCase().contains("could not be loaded") || e.getMessage().toLowerCase().contains("timeout")) {
                //5
                throw new BaseException(new ErrorMessage(MessageType.INVALID_FILE_FORMAT, "The uploaded DOCX file is corrupted or cannot be processed." + e.getMessage()));
            }

            //6
            throw new BaseException(new ErrorMessage(MessageType.DOCX_CONVERSION_FAILED, "ERROR occurred while LibreOffice was converting the file." + e.getMessage()));
        }
    }
}

