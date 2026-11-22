package starter.business.impl;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import starter.business.IDocumentService;
import starter.dto.FileRequestDTO;
import starter.exception.BaseException;
import starter.exception.ErrorMessage;
import starter.exception.MessageType;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.concurrent.TimeUnit;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

@Service("wordToPdfService")
public class WordToPdfService implements IDocumentService<FileRequestDTO> {

    @Value("${app.libreoffice.path}")
    private String sofficePath;

    @Value("${app.libreoffice.timeout-seconds:30}")
    private long conversionTimeoutSeconds;

    /**
     * Converts a DOCX file to PDF format using LibreOffice CLI (soffice.bin).
     *
     * @param fileDTO file DTO instance to be converted
     * @return byte array of the converted PDF file
     * @throws BaseException if the file is empty/invalid, conversion times out, or an I/O error occurs
     */
    @Override
    public byte[] run(FileRequestDTO fileDTO) {
        if (fileDTO == null || fileDTO.getFile() == null || fileDTO.getFile().isEmpty()) {
            throw new BaseException(new ErrorMessage(MessageType.FILE_IS_EMPTY, "File cannot be null or empty."));
        }
        MultipartFile file = fileDTO.getFile();

        // Fail-Fast: Validate DOCX archive structure before invoking LibreOffice
        boolean hasDocumentXml = false;
        try (ZipInputStream zis = new ZipInputStream(file.getInputStream())) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                if ("word/document.xml".equals(entry.getName())) {
                    hasDocumentXml = true;
                    break;
                }
            }
        } catch (IOException e) {
            throw new BaseException(new ErrorMessage(MessageType.INVALID_FILE_FORMAT, "The uploaded DOCX file is corrupted."));
        }

        if (!hasDocumentXml) {
            throw new BaseException(new ErrorMessage(MessageType.INVALID_FILE_FORMAT, "The uploaded file is not a valid DOCX archive."));
        }

        Path tempDir = null;
        Process process = null;
        try {
            tempDir = Files.createTempDirectory("word-to-pdf-");
            Path inputPath = tempDir.resolve("input.docx");
            Path outputPath = tempDir.resolve("input.pdf");
            Path profileDir = tempDir.resolve("profile");
            Path logPath = tempDir.resolve("libreoffice.log");

            Files.createDirectories(profileDir);
            file.transferTo(inputPath.toFile());

            Path executable = Path.of(sofficePath);
            String userInstallationUri = profileDir.toUri().toASCIIString();

            ProcessBuilder pb = new ProcessBuilder(
                    executable.toAbsolutePath().toString(),
                    "-env:UserInstallation=" + userInstallationUri,
                    "--headless",
                    "--invisible",
                    "--nologo",
                    "--nofirststartwizard",
                    "--norestore",
                    "--nodefault",
                    "--convert-to", "pdf:writer_pdf_Export",
                    "--outdir", tempDir.toAbsolutePath().toString(),
                    inputPath.toAbsolutePath().toString()
            );

            Path programDir = executable.getParent();
            if (programDir != null) {
                pb.directory(programDir.toFile());
            }

            // Merge stderr into stdout and redirect to a log file to prevent buffer deadlocks
            pb.redirectErrorStream(true);
            pb.redirectOutput(logPath.toFile());

            process = pb.start();

            boolean finished = process.waitFor(conversionTimeoutSeconds, TimeUnit.SECONDS);
            if (!finished) {
                String partialLog = Files.exists(logPath) ? Files.readString(logPath) : "No output";
                System.err.println("LibreOffice Timed Out. Log output: " + partialLog);
                throw new BaseException(new ErrorMessage(MessageType.DOCX_CONVERSION_FAILED, "Conversion timed out."));
            }

            int exitCode = process.exitValue();

            if (exitCode != 0 || !Files.exists(outputPath)) {

                String processOutput = Files.exists(logPath)
                        ? Files.readString(logPath)
                        : "No log available";

                System.err.println("Exit Code: " + exitCode);
                System.err.println("LibreOffice Output: " + processOutput);
                System.err.println("Expected PDF: " + outputPath);
                System.err.println("PDF Exists: " + Files.exists(outputPath));

                throw new BaseException(new ErrorMessage(
                        MessageType.DOCX_CONVERSION_FAILED,
                        "LibreOffice failed to convert the DOCX file."
                ));
            }

            return Files.readAllBytes(outputPath);

        } catch (BaseException e) {
            throw e;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new BaseException(new ErrorMessage(MessageType.DOCX_CONVERSION_FAILED, "Conversion was interrupted."));
        } catch (IOException e) {
            throw new BaseException(new ErrorMessage(MessageType.DOCX_CONVERSION_FAILED, "Failed to process temporary document files."));
        } finally {
            if (process != null) {
                process.descendants().forEach(ProcessHandle::destroyForcibly);
                if (process.isAlive()) {
                    process.destroyForcibly();
                }
            }
            if (tempDir != null) {
                deleteDirectoryRecursively(tempDir);
            }
        }
    }

    /**
     * Recursively deletes a directory and all of its contents, ignoring any I/O errors.
     *
     * @param path the root directory path to delete
     */
    private void deleteDirectoryRecursively(Path path) {
        try (var walk = Files.walk(path)) {
            walk.sorted(Comparator.reverseOrder())
                    .map(Path::toFile)
                    .forEach(File::delete);
        } catch (IOException ignored) {
        }
    }
}