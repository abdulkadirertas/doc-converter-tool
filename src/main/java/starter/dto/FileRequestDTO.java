package starter.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class FileRequestDTO {
    @NotNull(message = "You must upload a file")
    private MultipartFile file;
}
