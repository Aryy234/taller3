package com.programacion.taller3.springRagPgvector.config;

import com.agui.community.core.agent.Agent;
import com.agui.community.spring.ai.SpringAiAgent;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AgentConfig {

    //Agente que consume el frontend 06.chat-copilotkit
    @Bean
    public Agent agent(ChatClient chatClient) {
        return SpringAiAgent.builder(chatClient)
                .build();
    }
}
