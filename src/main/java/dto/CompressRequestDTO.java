package dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class CompressRequestDTO {

    @NotNull(message = "You must upload a pdf file.")
    private MultipartFile file;

    private String qualityLevel = "MEDIUM";

}
