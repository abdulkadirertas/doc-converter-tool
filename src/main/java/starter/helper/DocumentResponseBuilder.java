package starter.helper;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

@Component
public class DocumentResponseBuilder {

    /**
     * Builds a {@link ResponseEntity} to download the given data as a file attachment.
     *
     * @param data The byte content of the file
     * @param filename The name of the file to be downloaded
     * @param mediaType The media/MIME type of the file content
     * @return A response entity containing the file resource and download headers
     */
    public ResponseEntity<Resource> build(byte[] data, String filename, MediaType mediaType) {
        ByteArrayResource resource = new ByteArrayResource(data);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(mediaType)
                .contentLength(data.length)
                .body(resource);
    }
}
