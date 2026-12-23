package com.programacion.taller3.springRag;

import io.qdrant.client.QdrantClient;
import io.qdrant.client.QdrantGrpcClient;
import io.qdrant.client.grpc.Collections;
import io.qdrant.client.grpc.Points;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.tika.TikaDocumentReader;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.transformers.TransformersEmbeddingModel;
import org.springframework.core.io.FileSystemResource;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static io.qdrant.client.PointIdFactory.id;
import static io.qdrant.client.ValueFactory.value;
import static io.qdrant.client.VectorsFactory.vectors;

public class VectorStoreMain {

    static final String PDF =
            "/home/aryy/Documentos/springrag/2023-10-24-INSTRUCTIVO GENERAL DE TITULACIÓN DE GRADO-signed.pdf";
    static final String MODELOS = "file:/home/aryy/Documentos/Proyectos/taller3/modelos/";
    static final String COLECCION = "titulacion_nativo";

    static void main() throws Exception {
        //1. Leer el PDF y dividirlo en chunks
        List<Document> documents = new TikaDocumentReader(new FileSystemResource(PDF)).get();
        List<Document> chunks = TokenTextSplitter.builder()
                .withChunkSize(300)
                .build()
                .apply(documents);

        //2. Generar un vector por chunk, el modelo E5 espera el prefijo "passage: "
        List<String> textos = chunks.stream()
                .map(chunk -> "passage: " + chunk.getText())
                .toList();
        List<float[]> vectores = embedd(textos);

        try (QdrantClient client = new QdrantClient(
                QdrantGrpcClient.newBuilder("localhost", 6334, false).build())) {

            //3. Crear la coleccion solo si no existe
            if (!client.collectionExistsAsync(COLECCION).get()) {
                client.createCollectionAsync(COLECCION, Collections.VectorParams.newBuilder()
                        .setSize(vectores.getFirst().length)
                        .setDistance(Collections.Distance.Cosine)
                        .build()).get();
            }

            //4. Cada punto tiene: id + vector + payload (texto)
            List<Points.PointStruct> puntos = new ArrayList<>();
            for (int i = 0; i < textos.size(); i++) {
                //id fijo por chunk: al volver a ejecutar se reemplaza, no se duplica
                //debe ser UUID porque asi lo lee el VectorStore de Spring
                UUID uuid = UUID.nameUUIDFromBytes(("chunk-" + i).getBytes());

                puntos.add(Points.PointStruct.newBuilder()
                        .setId(id(uuid))
                        .setVectors(vectors(vectores.get(i)))
                        .putPayload("doc_content", value(textos.get(i)))
                        .putPayload("chunk_index", value(i))
                        .build());
            }

            //5. Guardar los puntos en Qdrant
            client.upsertAsync(COLECCION, puntos).get();

            System.out.println("Puntos guardados en " + COLECCION + ": " + client.countAsync(COLECCION).get());
        }
    }

    //Convierte los textos en vectores, en el mismo orden
    static List<float[]> embedd(List<String> textos) throws Exception {
        try (TransformersEmbeddingModel embeddingModel = new TransformersEmbeddingModel()) {
            embeddingModel.setModelResource(MODELOS + "model_O4.onnx");
            embeddingModel.setTokenizerResource(MODELOS + "tokenizer.json");
            embeddingModel.afterPropertiesSet();

            return embeddingModel.embed(textos);
        }
    }
}
