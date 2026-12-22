package com.programacion.taller3.springRag;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@SpringBootApplication
public class SpringAiRagMain {

    public static void main(String[] args) {
        SpringApplication.run(SpringAiRagMain.class, args);
    }

    @Bean
    public CommandLineRunner runner(VectorStore vectorStore) {
        return args -> {
            //Si la coleccion ya tiene datos no se vuelve a indexar
            if (!vectorStore.similaritySearch(
                    SearchRequest.builder().query("query: titulacion").topK(1).build()).isEmpty()) {
                System.out.println("El documento ya esta indexado en Qdrant");
                return;
            }

            Path pdfPath = Path.of(
                    "/home/aryy/Documentos/springrag/2023-10-24-INSTRUCTIVO GENERAL DE TITULACIÓN DE GRADO-signed.pdf");
            if (!Files.isRegularFile(pdfPath)) {
                System.out.println("No se encontro el PDF: " + pdfPath);
                return;
            }

            try (InputStream pdfInputStream = Files.newInputStream(pdfPath)) {
                Resource pdfResource = new InputStreamResource(pdfInputStream);

                //Extrae el texto por paginas
                //PagePdfDocumentReader reader = new PagePdfDocumentReader(pdfResource);

                //con tika extrae el contenido completo
                TikaDocumentReader reader = new TikaDocumentReader(pdfResource);

                TokenTextSplitter splitter = TokenTextSplitter.builder()
                        .withChunkSize(300)
                        .build();

                List<Document> documents = reader.get();

                List<Document> customChunks = splitter.apply(documents);

                System.out.println("Numero de chunks: " + customChunks.size());

                //El modelo E5 espera el prefijo "passage: " en los textos a indexar
                List<Document> passages = customChunks.stream()
                        .map(chunk -> chunk.mutate().text("passage: " + chunk.getText()).build())
                        .toList();

                //Genera los embeddings y los guarda en Qdrant
                vectorStore.add(passages);

                System.out.println("Chunks guardados en Qdrant: " + passages.size());
            }
        };
    }
}
