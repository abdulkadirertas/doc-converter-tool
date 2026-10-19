package starter.controller;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import starter.business.IDocumentService;
import starter.business.impl.PdfCompressionService;
import starter.business.impl.PdfMergeService;
import starter.business.impl.PdfToWordService;
import starter.business.impl.WordToPdfService;
import starter.dto.FileRequestDTO;
import starter.dto.MergeRequestDTO;
import starter.helper.DocumentResponseBuilder;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;



@RestController
@RequestMapping("/rest/api")
public class FileController {

    private final WordToPdfService wordToPdfService;
    private final PdfToWordService pdfToWordService;
    private final PdfMergeService pdfMergeService;
    private final PdfCompressionService pdfCompressionService;

    private final DocumentResponseBuilder responseBuilder;

    //Constructor
    public FileController(
            WordToPdfService wordToPdfService,
            PdfToWordService pdfToWordService,
            PdfMergeService pdfMergeService,
            PdfCompressionService pdfCompressionService,
            DocumentResponseBuilder responseBuilder){

        this.wordToPdfService = wordToPdfService;
        this.pdfToWordService = pdfToWordService;
        this.pdfMergeService = pdfMergeService;
        this.pdfCompressionService = pdfCompressionService;
        this.responseBuilder = responseBuilder;

    }


    @PostMapping(value = "/word-to-pdf", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<org.springframework.core.io.Resource> wordToPdf(@ModelAttribute FileRequestDTO request){
        byte[] convertedBytes = wordToPdfService.run(request);
        return responseBuilder.build(convertedBytes, "converted.pdf", MediaType.APPLICATION_PDF);
    }

    @PostMapping(value = "/pdf-to-word", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<org.springframework.core.io.Resource> pdfToWord(@ModelAttribute FileRequestDTO request){
        byte[] convertedBytes = pdfToWordService.run(request);
        return responseBuilder.build(convertedBytes, "converted.docx",
                MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.wordprocessingml.document"));
    }

    @PostMapping(value = "/merge", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<org.springframework.core.io.Resource> mergePdfs(@ModelAttribute MergeRequestDTO request){
        byte[] convertedBytes = pdfMergeService.run(request);
        return responseBuilder.build(convertedBytes, "merged.pdf", MediaType.APPLICATION_PDF);
    }

    @PostMapping(value = "/compress", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Resource> compressPdf(@ModelAttribute FileRequestDTO request){

        byte[] convertedBytes = pdfCompressionService.run(request);
        return responseBuilder.build(convertedBytes, "compressed.pdf", MediaType.APPLICATION_PDF);
    }


}
