package com.curso;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.web.client.RestClientCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

@Configuration
public class Configuracion {

	@Bean
	ChatClient chatClient(ChatClient.Builder builder) {
        return builder.build();
    }	
	
    @Bean
    @ConditionalOnProperty(name = "curso.ollama.thinking", havingValue = "false")
    RestClientCustomizer desactivarThinking() {
        ObjectMapper mapper = new ObjectMapper();
        return builder -> builder.requestInterceptor((request, body, execution) -> {
            if (request.getURI().getPath().endsWith("/chat/completions")) {
                // Añadimos "reasoning_effort": "none" al JSON que envía Spring AI
                ObjectNode json = (ObjectNode) mapper.readTree(body);
                json.put("reasoning_effort", "none");
                byte[] nuevoBody = mapper.writeValueAsBytes(json);
                request.getHeaders().setContentLength(nuevoBody.length);
                return execution.execute(request, nuevoBody);
            }
            return execution.execute(request, body);
        });
    }	
	
	
}
