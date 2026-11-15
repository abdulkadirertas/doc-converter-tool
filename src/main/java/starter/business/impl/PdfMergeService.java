package starter.business.impl;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.encryption.InvalidPasswordException;
import starter.business.IDocumentService;
import starter.dto.MergeRequestDTO;
import org.apache.pdfbox.io.IOUtils;
import org.apache.pdfbox.multipdf.PDFMergerUtility;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.multipart.MultipartFile;
import starter.exception.BaseException;
import starter.exception.ErrorMessage;
import starter.exception.MessageType;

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
     * @throws BaseException
     * 1- If the number of files uploaded is not valid
     * 2- If the file is null or empty
     * 3- If one of the PDF files is encrypted
     * 4- If one of the uploaded files is corrupted or not a valid PDF.
     * 5- If the merge process failed
     */
    public byte[] run(MergeRequestDTO fileDTO) {

        if (fileDTO == null|| fileDTO.getFiles() == null || fileDTO.getFiles().size() < 2 || fileDTO.getFiles().size()>10) {
            //1
            throw new BaseException(new ErrorMessage(MessageType.ILLEGAL_ARGUMENT, "You must upload minimum 2, maximum 10 files."));
        }

        List<MultipartFile> files = fileDTO.getFiles();

        PDFMergerUtility merger = new PDFMergerUtility();
        List<File> tempFiles = new ArrayList<>();

        try (ByteArrayOutputStream outputStream =
                     new ByteArrayOutputStream()) {

            merger.setDestinationStream(outputStream);

            for (MultipartFile file : files) {
                if (file == null || file.isEmpty()) {
                    //2
                    throw new BaseException(new ErrorMessage(MessageType.FILE_IS_EMPTY, "PDF file cannot be empty."));
                }

                //PDF box v3x does not accept stream inputs. So, we must create temp files
                File tempFile = File.createTempFile("pdf-", ".pdf");
                tempFiles.add(tempFile);
                file.transferTo(tempFile);

                try (PDDocument ignored = Loader.loadPDF(tempFile)) {
                } catch (InvalidPasswordException e) {
                    //3
                    throw new BaseException(new ErrorMessage(MessageType.PDF_IS_ENCRYPTED, "One of the PDF files is encrypted."));
                } catch (IOException e) {
                    //4 corrupted or not a pdf (has wrong extension)
                    throw new BaseException(new ErrorMessage(MessageType.PDF_CORRUPTED, "One of the uploaded files is corrupted or not a valid PDF."));
                }

                merger.addSource(tempFile);
            }

            merger.mergeDocuments(
                    IOUtils.createTempFileOnlyStreamCache()
            );

            return outputStream.toByteArray();

        }catch (IOException e) {
            //5
            throw new BaseException(new ErrorMessage(MessageType.PDF_MERGE_FAILED, e.getMessage()));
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
