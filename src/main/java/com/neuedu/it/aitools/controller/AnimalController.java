package com.neuedu.it.aitools.controller;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.ExtractedTextFormatter;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.ai.vectorstore.SimpleVectorStore;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@CrossOrigin
@RequestMapping("/ai/animal")
public class AnimalController {
    @Autowired
    private VectorStore vectorStore;
    @Autowired
    @Qualifier("animalChatClient")
    private ChatClient chatClient;
    @PostMapping("/upload")
    public String upload(MultipartFile file) throws IOException {
        if (file.isEmpty())
            return "请选择文件";
        File ff = new File(file.getOriginalFilename()+".json");
        if (ff.exists()){
            ((SimpleVectorStore)vectorStore).load(ff);
            return "文件已存在";
        }
        String filepath = getClass().getResource("").getPath() + UUID.randomUUID() + "/" +file.getOriginalFilename();
        File pdfFile = new File(filepath);
        pdfFile.getParentFile().mkdirs();
        file.transferTo(new File(filepath));
        String pdfpath = "file:"+filepath;
        PagePdfDocumentReader pagePdfDocumentReader = new PagePdfDocumentReader(pdfpath,
                PdfDocumentReaderConfig.builder()
                        .withPageTopMargin(0)
                        .withPageExtractedTextFormatter(ExtractedTextFormatter.defaults())
                        .withPagesPerDocument(1)
                        .build());
        List<Document> documents = pagePdfDocumentReader.read();
        for (Document document : documents) {
            System.out.println(document.getText());
            System.out.println("------------------------");
        }
        vectorStore.add(documents);
        ((SimpleVectorStore)vectorStore).save(new File(ff.getPath()));
        return "{\"msg\":\"上传成功\"}";
    }

    @GetMapping( "/query")
    public Map<String, Object> query(String question){
        String result = chatClient.prompt()
                .user(question)
                .call()
                .content();
        return Map.of("data",result);
    }
}
