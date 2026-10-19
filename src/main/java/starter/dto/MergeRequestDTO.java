package starter.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Data
public class MergeRequestDTO {

    @NotNull(message = "You must upload minimum 2 files.")
    @Size(min = 2, max=10, message = "You must upload minimum 2, maximum 10 files.")
    private List<MultipartFile> files;
}
