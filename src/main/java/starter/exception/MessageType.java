package starter.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum MessageType {

    // General & System Errors (1000 - 1999)
    ILLEGAL_ARGUMENT("1001", "Incompatible or invalid input parameter.", HttpStatus.BAD_REQUEST),
    NO_HANDLER_FOUND("1002", "Requested endpoint was not found.", HttpStatus.NOT_FOUND),
    INTERNAL_SERVER_ERROR("1003", "An internal server error occurred.", HttpStatus.INTERNAL_SERVER_ERROR),
    GENERAL_EXCEPTION("9999", "An unexpected error occurred.", HttpStatus.INTERNAL_SERVER_ERROR),

    // File Processing & Upload Errors (2000 - 2999)
    FILE_NOT_FOUND("2001", "The specified file was not found.", HttpStatus.NOT_FOUND),
    FILE_IS_EMPTY("2002", "Uploaded file is empty.", HttpStatus.BAD_REQUEST),
    INVALID_FILE_FORMAT("2003", "Invalid file format. Only PDF and DOCX files are allowed.", HttpStatus.UNSUPPORTED_MEDIA_TYPE),
    FILE_SIZE_EXCEEDED("2004", "Uploaded file size exceeds the maximum permitted limit.", HttpStatus.BAD_REQUEST),
    FILE_READ_ERROR("2005", "Failed to read the input file stream.", HttpStatus.INTERNAL_SERVER_ERROR),
    FILE_WRITE_ERROR("2006", "Failed to write or save the output file.", HttpStatus.INTERNAL_SERVER_ERROR),

    // PDF Operation Errors (3000 - 3999)
    PDF_CONVERSION_FAILED("3001", "Failed to convert PDF to DOCX format.", HttpStatus.INTERNAL_SERVER_ERROR),
    DOCX_CONVERSION_FAILED("3002", "Failed to convert DOCX to PDF format.", HttpStatus.INTERNAL_SERVER_ERROR),
    PDF_MERGE_FAILED("3003", "An error occurred while merging PDF files.", HttpStatus.INTERNAL_SERVER_ERROR),
    PDF_COMPRESSION_FAILED("3004", "An error occurred while compressing the PDF file.", HttpStatus.INTERNAL_SERVER_ERROR),
    PDF_IS_ENCRYPTED("3005", "The PDF file is password protected or encrypted. Please remove encryption first.", HttpStatus.BAD_REQUEST),
    PDF_CORRUPTED("3006", "The PDF file structure is corrupted or invalid.", HttpStatus.BAD_REQUEST);

    private final String code;
    private final String message;
    private final HttpStatus status;

    MessageType(String code, String message, HttpStatus status) {
        this.code = code;
        this.message = message;
        this.status = status;
    }

    public HttpStatus getHttpStatus(){
        return this.status;
    }
}