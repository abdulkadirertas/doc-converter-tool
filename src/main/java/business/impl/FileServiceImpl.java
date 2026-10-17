package business.impl;

import business.IFileService;
import dto.CompressRequestDTO;
import dto.FileRequestDTO;
import dto.MergeRequestDTO;
import org.apache.pdfbox.io.IOUtils;
import org.apache.pdfbox.multipdf.PDFMergerUtility;

import org.jodconverter.core.DocumentConverter;
import org.jodconverter.core.document.DefaultDocumentFormatRegistry;
import org.jodconverter.core.document.DocumentFormat;
import org.jodconverter.core.office.OfficeException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;


@Service
public class FileServiceImpl implements IFileService {

    //JodConverter
    private DocumentConverter documentConverter;

    /**
     * Converts word file into pdf file
     * @param fileDTO the file dto object to be converted to pdf
     * @return byte array of the converted file
     */
    public byte[] convertWordToPdf(FileRequestDTO fileDTO){
        MultipartFile file = fileDTO.getFile();

        return convert(file, DefaultDocumentFormatRegistry.DOCX, DefaultDocumentFormatRegistry.PDF);
    }


    /**
     * Converts only the text data
    public byte[] convertPdfToWord(FileRequestDTO fileDTO){
        MultipartFile file = fileDTO.getFile();

        try (PDDocument pdfDocument = Loader.loadPDF(file.getBytes());
             XWPFDocument wordDocument = new XWPFDocument();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            //extract text from the pdf
            PDFTextStripper pdfTextStripper = new PDFTextStripper();
            String text = pdfTextStripper.getText(pdfDocument);

            //Write to word
            for (String line : text.split("\\R")) {
                XWPFParagraph paragraph = wordDocument.createParagraph();

                XWPFRun run = paragraph.createRun();
                run.setText(line);
            }

            //Write the 'word' document to the output stream
            wordDocument.write(outputStream);

            return outputStream.toByteArray();

        }catch (IOException e){
            throw new RuntimeException("ERROR occurred while converting PDF to WORD");
        }
    }

     ***/


    public byte[] convertPdfToWord(FileRequestDTO fileDTO){
        MultipartFile file = fileDTO.getFile();
        return convert(file, DefaultDocumentFormatRegistry.PDF, DefaultDocumentFormatRegistry.DOCX);
    }

    public byte[] mergePdfs(MergeRequestDTO fileDTO) {
        List<MultipartFile> files = fileDTO.getFiles();

        if (files == null || files.size() < 2) {
            throw new IllegalArgumentException(
                    "At least two PDF files are required."
            );
        }

        PDFMergerUtility merger = new PDFMergerUtility();
        List<File> tempFiles = new ArrayList<>();

        try (ByteArrayOutputStream outputStream =
                     new ByteArrayOutputStream()) {

            merger.setDestinationStream(outputStream);

            for (MultipartFile file : files) {
                if (file == null || file.isEmpty()) {
                    throw new IllegalArgumentException(
                            "PDF file cannot be empty."
                    );
                }

                //PDF box v3x does not accept stream inputs. So, we must create temp files
                File tempFile = File.createTempFile("pdf-", ".pdf");
                tempFiles.add(tempFile);
                file.transferTo(tempFile);

                merger.addSource(tempFile);
            }

            merger.mergeDocuments(
                    IOUtils.createTempFileOnlyStreamCache()
            );

            return outputStream.toByteArray();

        } catch (IOException e) {
            throw new RuntimeException(
                    "PDF files could not be merged.", e
            );
        } finally {
            for (File tempFile : tempFiles) {
                try {
                    Files.deleteIfExists(tempFile.toPath());
                } catch (IOException ignored) {

                }
            }
        }
    }

    public byte[] compressPdf(CompressRequestDTO fileDTO){


        return null;
    }


    /**
     * Helper conversion method. Converts from the source format to the targeted format using JodConverter.
     * @param file file to be converted
     * @param sourceFormat source (input) format of the file
     * @param outputFormat output format of the file
     * @return byte array of the output stream
     */
    private byte[] convert(MultipartFile file, DocumentFormat sourceFormat, DocumentFormat outputFormat){
        try(InputStream inputStream = file.getInputStream();
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream()){

            documentConverter.convert(inputStream)
                    .as(sourceFormat)
                    .to(outputStream)
                    .as(outputFormat)
                    .execute();

            return outputStream.toByteArray();

        }catch (IOException e){
            throw new RuntimeException("ERROR occurred while writing or reading the file stream.");

        }catch (OfficeException e){
            throw new RuntimeException("ERROR occurred while LibreOffice is converting the file.");

        }
    }
}
