package starter.business.impl;

import starter.dto.FileRequestDTO;
import starter.helper.DocumentConversionHelper;
import org.jodconverter.core.document.DefaultDocumentFormatRegistry;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service("pdfToWordService")
public class PdfToWordService {

    private final DocumentConversionHelper conversionHelper;

    public PdfToWordService(DocumentConversionHelper conversionHelper){
        this.conversionHelper = conversionHelper;
    }

    /**
     * Converts pdf file into word file
     * @param fileDTO File dto object
     * @return byte array of the output source
     */
    public byte[] run(FileRequestDTO fileDTO){
        MultipartFile file = fileDTO.getFile();
        return conversionHelper.convert(file, DefaultDocumentFormatRegistry.PDF, DefaultDocumentFormatRegistry.DOCX);
    }

}
