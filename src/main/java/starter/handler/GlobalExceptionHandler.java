package starter.handler;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import starter.dto.ExceptionResponseDTO;
import starter.exception.BaseException;
import starter.exception.MessageType;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Date;

@ControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles custom application exceptions derived from BaseException.
     * Extracts the HTTP status dynamically from the associated MessageType
     * or defaults to HTTP 400 Bad Request.
     *
     * @param exception the thrown BaseException instance
     * @param request the current web request details
     * @return a ResponseEntity containing the structured ExceptionResponseDTO and corresponding HTTP status
     */
    @ExceptionHandler(value = {BaseException.class})
    public ResponseEntity<ExceptionResponseDTO<String>> handleBaseException(BaseException exception, WebRequest request) {

        MessageType messageType = exception.getErrorMessage() != null
                ? exception.getErrorMessage().getMessageType()
                : null;

        // Fetch the HTTP Status from the message type (bad request if the message type is null)
        HttpStatus status = (messageType != null && messageType.getHttpStatus() != null)
                ? messageType.getHttpStatus()
                : HttpStatus.BAD_REQUEST;

        // Return dynamic http response
        return ResponseEntity
                .status(status)
                .body(createApiError(exception.getMessage(), request, status));


    }


    /**
     * Helper method to construct a standard ExceptionResponseDTO object.
     *
     * @param <E> the type of the error message
     * @param message the detailed error message or object
     * @param request the current web request details used to extract the URI path
     * @param httpStatus the HTTP status code assigned to the response
     * @return a populated ExceptionResponseDTO instance
     */
    public <E> ExceptionResponseDTO<E> createApiError(E message, WebRequest request, HttpStatus httpStatus) {
        ExceptionResponseDTO<E> exceptionResponseDTO = new ExceptionResponseDTO<>();

        exceptionResponseDTO.setStatus(httpStatus.value());
        exceptionResponseDTO.setCreateTime(new Date());
        exceptionResponseDTO.setHostName(getHostname());
        exceptionResponseDTO.setPath(request.getDescription(false).substring(4));
        exceptionResponseDTO.setMessage(message);


        return exceptionResponseDTO;
    }

    /**
     * Helper method to retrieve the server's local hostname.
     *
     * @return the local hostname string, or "UNKNOWN_HOST" if resolution fails
     */
    private String getHostname() {
        try {
            return InetAddress.getLocalHost().getHostName();
        } catch (UnknownHostException e) {
            return "UNKNOWN_HOST";
        }
    }

    /**
     * Handles all unhandled, generic system runtime exceptions (e.g., NullPointerException).
     * Returns a standard HTTP 500 Internal Server Error response to shield internal details.
     *
     * @param exception the uncaught Exception instance
     * @param request the current web request details
     * @return a ResponseEntity containing the error response payload with HTTP status 500
     */
    @ExceptionHandler(value = {Exception.class})
    public ResponseEntity<ExceptionResponseDTO<String>> handleGenericException(Exception exception, WebRequest request) {
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(createApiError("An unexpected error occurred: " + exception.getMessage(), request, HttpStatus.INTERNAL_SERVER_ERROR));
    }


    /**
     * Handles size exceeded exception
     * @param exception the exception instance
     * @param request the current web request details
     * @return a ResponseEntity containing the error response with HTTP status 400
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ExceptionResponseDTO<String>> handleMaxSizeException(MaxUploadSizeExceededException exception, WebRequest request) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(createApiError("Uploaded file exceeds the maximum allowed size. " + exception.getMessage(), request, HttpStatus.BAD_REQUEST ));
    }
}

