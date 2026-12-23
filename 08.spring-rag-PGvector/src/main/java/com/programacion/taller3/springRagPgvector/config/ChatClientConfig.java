package com.programacion.taller3.springRagPgvector.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

@Configuration
public class ChatClientConfig {

    @Value("classpath:/prompts/system-prompt.st")
    private Resource systemPrompt;

    @Value("classpath:/prompts/rag-prompt.st")
    private Resource ragPrompt;

    @Bean
    public ChatClient chatClient(ChatClient.Builder builder, VectorStore vectorStore) {
        //Busca en PGvector los chunks mas parecidos a la pregunta y los agrega al prompt
        QuestionAnswerAdvisor ragAdvisor = QuestionAnswerAdvisor.builder(vectorStore)
                .searchRequest(SearchRequest.builder().topK(5).build())
                .promptTemplate(new PromptTemplate(ragPrompt))
                .build();

        return builder
                .defaultSystem(systemPrompt)
                .defaultAdvisors(ragAdvisor, new SimpleLoggerAdvisor())
                .build();
    }
}
