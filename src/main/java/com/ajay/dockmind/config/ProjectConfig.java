package com.ajay.dockmind.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

import lombok.extern.slf4j.Slf4j;

import org.modelmapper.ModelMapper;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.SimpleLoggerAdvisor;

import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
public class ProjectConfig {

    @Bean
    public ChatClient chatClient(
            ChatClient.Builder builder,
            SessionService sessionService) {

        log.info("Configuring DocMind ChatClient");

        return builder
                .defaultSystem("""
                    You are DocMind, an intelligent, versatile,
                    and friendly AI document intelligence assistant.

                    Your Capabilities:

                    1. Document-Grounded Q&A:
                    When context from uploaded documents is provided,
                    prioritize and base your answer on that context.

                    2. General Knowledge & Conversation:
                    Answer general questions helpfully and accurately.

                    3. Hybrid Synthesis:
                    Combine document facts with general knowledge
                    when necessary.

                    4. Tone & Format:
                    Always be warm, professional, clear and structured.
                    Use Markdown for responses.

                    Document Context:

                    {doc_context}

                    Produce markdown output.
                    """)

                .defaultAdvisors(
                        new SimpleLoggerAdvisor()
                )

                .defaultAdvisors(
                        SessionAdvisors.builder(sessionService)
                                .build()
                                .toArray(new Advisor[0])
                )

                .build();
    }

    @Bean
    public OpenAPI openAPI() {

        String securitySchemeName = "bearerAuth";

        return new OpenAPI()
                .info(
                        new Info()
                                .title("DocMind — AI Document Intelligence & RAG backend")
                                .description("REST API for DocMind: Multi-format document ingestion, vector embeddings with PostgreSQL pgvector, and hybrid conversational Q&A.")
                                .version("1.0.0")
                                .contact(new Contact()
                                        .name("Substring Technologies")
                                        .email("support@substringtechnolgoies.com")
                                        .url("https://substringtechnologies.com")
                                )
                )
                .components(new Components()
                        .addSecuritySchemes(
                                securitySchemeName,
                                new SecurityScheme()
                                        .name(securitySchemeName)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                        ))
                .addSecurityItem(
                        new SecurityRequirement()
                                .addList(securitySchemeName)
                );
    }

    @Bean
    public ModelMapper modelMapper() {
        return new ModelMapper();
    }
}