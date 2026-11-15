package starter.business.impl;

import starter.business.IDocumentService;
import starter.dto.FileRequestDTO;
import starter.exception.BaseException;
import starter.exception.ErrorMessage;
import starter.exception.MessageType;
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
     * @throws BaseException if the file is null or empty
     */
    public byte[] run(FileRequestDTO fileDTO){
        if(fileDTO == null || fileDTO.getFile() == null || fileDTO.getFile().isEmpty()){
            throw new BaseException(new ErrorMessage(MessageType.FILE_IS_EMPTY, "File cannot be null or empty."));
        }
        MultipartFile file = fileDTO.getFile();

        return conversionHelper.convert(file, DefaultDocumentFormatRegistry.DOCX, DefaultDocumentFormatRegistry.PDF);
    }
}
