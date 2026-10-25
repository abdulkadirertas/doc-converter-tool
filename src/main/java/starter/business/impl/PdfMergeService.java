package starter.business.impl;

import starter.business.IDocumentService;
import starter.dto.MergeRequestDTO;
import org.apache.pdfbox.io.IOUtils;
import org.apache.pdfbox.multipdf.PDFMergerUtility;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.multipart.MultipartFile;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;


@Service("pdfMergeService")
@Validated
public class PdfMergeService implements IDocumentService<MergeRequestDTO> {


    /**
     * Merges pdf files.
     * @param fileDTO dto object containing files
     * @return byte array of the output source
     * @throws IllegalArgumentException
     * 1- If the number of files uploaded is not valid
     * 2- If the file is null or empty
     * @throws RuntimeException If the merging process failed
     */
    public byte[] run(MergeRequestDTO fileDTO) {
        List<MultipartFile> files = fileDTO.getFiles();

        if (files == null || files.size() < 2 || files.size()>10) {
            throw new IllegalArgumentException(
                    "You must upload minimum 2, maximum 10 files."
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
}
