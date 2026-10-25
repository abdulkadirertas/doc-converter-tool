package starter.business.impl;

import starter.business.IDocumentService;
import starter.dto.FileRequestDTO;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.cos.COSName;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDResources;
import org.apache.pdfbox.pdmodel.graphics.PDXObject;
import org.apache.pdfbox.pdmodel.graphics.image.JPEGFactory;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.springframework.stereotype.Service;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

@Service("pdfCompressionService")
public class PdfCompressionService implements IDocumentService<FileRequestDTO> {

    /**
     * Compresses the PDF file.
     * @param fileDTO File dto object
     * @return byte array of the output source
     * @throws IllegalArgumentException If the file dto the file is null or empty
     * @throws RuntimeException If the compression process failed
     */
    public byte[] run(FileRequestDTO fileDTO){

        if (fileDTO == null || fileDTO.getFile() == null || fileDTO.getFile().isEmpty()) {
            throw new IllegalArgumentException("Compression requires a valid PDF file.");
        }

        try(PDDocument document = Loader.loadPDF(fileDTO.getFile().getBytes());
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream()){

            for(PDPage page: document.getPages()){
                //Compress the image with a default value
                compressImagesOnPage(document, page, 0.5f);
            }

            document.save(outputStream);
            return outputStream.toByteArray();
        }catch (IOException e){
            throw new RuntimeException("ERROR occurred while saving the compressed file.", e);
        }
    }


    /**
     * Compresses the images on the given page
     * @param document PDF document
     * @param page A page of the document
     * @param quality Image quality ratio
     * @throws IOException If an I/O error occurs while reading or processing the images
     */
    private void compressImagesOnPage(PDDocument document, PDPage page, float quality) throws IOException {
        PDResources resources = page.getResources();
        if (resources == null) return;

        for (COSName name : resources.getXObjectNames()) {
            PDXObject xobject = resources.getXObject(name);

            if (xobject instanceof PDImageXObject) {
                PDImageXObject image = (PDImageXObject) xobject;
                BufferedImage bufferedImage = image.getImage();

                // reconvert the image with specific quality
                PDImageXObject compressedImage = JPEGFactory.createFromImage(document, bufferedImage, quality);

                // replace image with compressed image
                resources.put(name, compressedImage);
            }
        }
    }
}
