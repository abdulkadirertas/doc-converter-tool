package business;

import dto.CompressRequestDTO;
import dto.FileRequestDTO;
import dto.MergeRequestDTO;

public interface IFileService {

    public byte[] convertWordToPdf(FileRequestDTO fileDTO);

    public byte[] convertPdfToWord(FileRequestDTO fileDTO);

    public byte[] mergePdfs(MergeRequestDTO fileDTO);

    public byte[] compressPdf(CompressRequestDTO fileDTO);
}
