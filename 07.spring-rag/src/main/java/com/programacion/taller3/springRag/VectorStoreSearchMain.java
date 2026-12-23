package com.programacion.taller3.springRag;

import io.qdrant.client.QdrantClient;
import io.qdrant.client.QdrantGrpcClient;
import io.qdrant.client.grpc.Points;
import org.springframework.ai.transformers.TransformersEmbeddingModel;

import java.util.List;

import static io.qdrant.client.QueryFactory.nearest;
import static io.qdrant.client.WithPayloadSelectorFactory.enable;

public class VectorStoreSearchMain {

    static final String MODELOS = "file:/home/aryy/Documentos/Proyectos/taller3/modelos/";
    static final String COLECCION = "titulacion_nativo";

    static void main() throws Exception {
        var pregunta = "¿Cuáles son las modalidades de titulación?";

        //El modelo E5 espera el prefijo "query: " en las preguntas
        float[] vector = embedd("query: " + pregunta);

        try (QdrantClient client = new QdrantClient(
                QdrantGrpcClient.newBuilder("localhost", 6334, false).build())) {

            //Consulta: los 3 puntos mas cercanos al vector de la pregunta
            Points.QueryPoints querySpec = Points.QueryPoints.newBuilder()
                    .setCollectionName(COLECCION)
                    .setQuery(nearest(vector))
                    .setLimit(3)
                    .setWithPayload(enable(true)) //sin esto no devuelve el texto
                    .build();

            List<Points.ScoredPoint> resultados = client.queryAsync(querySpec).get();

            System.out.println("Pregunta: " + pregunta);
            for (Points.ScoredPoint punto : resultados) {
                System.out.printf("%nScore: %.4f%n%s%n",
                        punto.getScore(),
                        punto.getPayloadOrThrow("doc_content").getStringValue());
            }
        }
    }

    //Convierte el texto en un vector con el mismo modelo usado para indexar
    static float[] embedd(String text) throws Exception {
        try (TransformersEmbeddingModel embeddingModel = new TransformersEmbeddingModel()) {
            embeddingModel.setModelResource(MODELOS + "model_O4.onnx");
            embeddingModel.setTokenizerResource(MODELOS + "tokenizer.json");
            embeddingModel.afterPropertiesSet();

            return embeddingModel.embed(text);
        }
    }
}
