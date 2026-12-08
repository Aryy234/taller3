package com.programacion.taller3.springPrompt.config;

import com.agui.community.core.agent.Agent;
import com.agui.community.spring.ai.SpringAiAgent;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;

@Configuration
public class AgentConfig {

    @Value("classpath:/prompts/system-prompt.st")
    private Resource systemPrompt;

    @Bean
    public Agent agent(ChatClient.Builder chatClientBuilder) {
        ChatClient client = chatClientBuilder
                .defaultSystem(systemPrompt)
                .defaultAdvisors(new SimpleLoggerAdvisor())
                .build();

        return SpringAiAgent.builder(client)
                .build();
    }
}
