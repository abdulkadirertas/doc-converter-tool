package starter.business.impl;

import starter.business.IDocumentService;
import starter.dto.FileRequestDTO;
import starter.helper.DocumentConversionHelper;
import org.jodconverter.core.document.DefaultDocumentFormatRegistry;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service("wordToPdfService")
public class WordToPdfService implements IDocumentService<FileRequestDTO> {

    private final DocumentConversionHelper conversionHelper;

    public WordToPdfService(DocumentConversionHelper conversionHelper){
        this.conversionHelper = conversionHelper;
    }


    /**
     * Converts word file into pdf file
     * @param fileDTO the file dto object to be converted to pdf
     * @return byte array of the converted file
     */
    public byte[] run(FileRequestDTO fileDTO){
        MultipartFile file = fileDTO.getFile();

        return conversionHelper.convert(file, DefaultDocumentFormatRegistry.DOCX, DefaultDocumentFormatRegistry.PDF);
    }
}
