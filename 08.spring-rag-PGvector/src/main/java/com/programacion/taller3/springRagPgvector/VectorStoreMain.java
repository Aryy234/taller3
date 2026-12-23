package com.programacion.taller3.springRagPgvector;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.core.io.ClassPathResource;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

//Pipeline de carga: PDF -> chunks -> embeddings -> PGvector
public class VectorStoreMain {

    static final String PDF = "docs/instructivo-titulacion.pdf";

    static void main() {
        //Arranca Spring sin servidor web, solo para obtener el VectorStore
        try (var context = new SpringApplicationBuilder(SpringRagPgVectorMain.class)
                .web(WebApplicationType.NONE)
                .run()) {
            VectorStore vectorStore = context.getBean(VectorStore.class);

            //1. Leer el PDF y dividirlo en chunks
            List<Document> documents = new TikaDocumentReader(new ClassPathResource(PDF)).get();
            List<Document> chunks = TokenTextSplitter.builder()
                    .withChunkSize(300)
                    .build()
                    .apply(documents);

            //2. El modelo E5 espera el prefijo "passage: " en los textos a indexar
            List<Document> passages = new ArrayList<>();
            for (int i = 0; i < chunks.size(); i++) {
                passages.add(chunks.get(i).mutate()
                        //id fijo por chunk: al volver a ejecutar se reemplaza, no se duplica
                        .id(UUID.nameUUIDFromBytes(("chunk-" + i).getBytes()).toString())
                        .text("passage: " + chunks.get(i).getText())
                        .build());
            }

            //3. Genera los embeddings y los guarda en PGvector
            vectorStore.add(passages);

            System.out.println("Chunks guardados en PGvector: " + passages.size());
        }
    }
}
