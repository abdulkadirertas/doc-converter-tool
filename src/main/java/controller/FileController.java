package controller;

import business.impl.FileServiceImpl;
import dto.CompressRequestDTO;
import dto.FileRequestDTO;
import dto.MergeRequestDTO;
import helper.BuildFileResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("rest/api")
public class FileController {
    @Autowired
    private FileServiceImpl fileService;

    private BuildFileResponse responseBuilder;

    @PostMapping(value = "/word-to-pdf", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<org.springframework.core.io.Resource> wordToPdf(@ModelAttribute FileRequestDTO request){
        byte[] convertedBytes = fileService.convertWordToPdf(request);
        return responseBuilder.build(convertedBytes, "converted.pdf", MediaType.APPLICATION_PDF);
    }

    @PostMapping(value = "/pdf-to-word", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<org.springframework.core.io.Resource> pdfToWord(@ModelAttribute FileRequestDTO request){
        byte[] convertedBytes = fileService.convertPdfToWord(request);
        return responseBuilder.build(convertedBytes, "converted.docx",
                MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.wordprocessingml.document"));
    }

    @PostMapping(value = "/merge", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<org.springframework.core.io.Resource> mergePdfs(@ModelAttribute MergeRequestDTO request){
        byte[] convertedBytes = fileService.mergePdfs(request);
        return responseBuilder.build(convertedBytes, "merged.pdf", MediaType.APPLICATION_PDF);
    }

    @PostMapping(value = "/compress", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Resource> compressPdf(@ModelAttribute CompressRequestDTO request){

        byte[] convertedBytes = fileService.compressPdf(request);
        return responseBuilder.build(convertedBytes, "compressed.pdf", MediaType.APPLICATION_PDF);
    }
}
