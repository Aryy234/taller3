package com.programacion.taller3.springRagPgvector;

import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.builder.SpringApplicationBuilder;

import java.util.List;

//Pipeline de consulta: pregunta -> embedding -> chunks mas parecidos
public class VectorStoreSearchMain {

    static void main() {
        var pregunta = "¿Cuáles son las modalidades de titulación?";

        try (var context = new SpringApplicationBuilder(SpringRagPgVectorMain.class)
                .web(WebApplicationType.NONE)
                .run()) {
            VectorStore vectorStore = context.getBean(VectorStore.class);

            //El modelo E5 espera el prefijo "query: " en las preguntas
            SearchRequest searchRequest = SearchRequest.builder()
                    .query("query: " + pregunta)
                    .topK(3)
                    .build();

            List<Document> resultados = vectorStore.similaritySearch(searchRequest);

            System.out.println("Pregunta: " + pregunta);
            for (Document documento : resultados) {
                System.out.printf("%nScore: %.4f%n%s%n", documento.getScore(), documento.getText());
            }
        }
    }
}
