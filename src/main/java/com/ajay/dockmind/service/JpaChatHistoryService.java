package com.ajay.dockmind.service;

import com.ajay.dockmind.entity.ChatMessage;
import com.ajay.dockmind.entity.Conversation;
import com.ajay.dockmind.entity.MessageType;
import com.ajay.dockmind.repository.ChatMessageRepository;
import com.ajay.dockmind.repository.ConversationRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class JpaChatHistoryService {

    private final ChatMessageRepository chatMessageRepository;
    private final ConversationRepository conversationRepository;

    @Transactional
    public void add(String conversationId, List<Message> messages) {

        if (messages == null || messages.isEmpty()) {
            return;
        }

        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseGet(() -> {
                    log.warn("Conversation {} not found. Creating placeholder.", conversationId);

                    return conversationRepository.save(
                            Conversation.builder()
                                    .id(conversationId)
                                    .title("New Conversation")
                                    .createdAt(LocalDateTime.now())
                                    .updatedAt(LocalDateTime.now())
                                    .build()
                    );
                });

        for (Message msg : messages) {

            MessageType type = switch (msg.getMessageType()) {
                case USER -> MessageType.USER;
                case ASSISTANT -> MessageType.ASSISTANT;
                case SYSTEM -> MessageType.SYSTEM;
                default -> MessageType.USER;
            };

            ChatMessage chatMessage = ChatMessage.builder()
                    .conversation(conversation)
                    .messageType(type)
                    .content(msg.getText())
                    .createdAt(LocalDateTime.now())
                    .build();

            chatMessageRepository.save(chatMessage);
        }

        conversation.setUpdatedAt(LocalDateTime.now());
        conversationRepository.save(conversation);
    }

    @Transactional(readOnly = true)
    public List<Message> get(String conversationId) {

        List<ChatMessage> all =
                chatMessageRepository.findLastNMessages(conversationId, 10);

        if (all.isEmpty()) {
            return Collections.emptyList();
        }

        all.sort(Comparator.comparing(ChatMessage::getCreatedAt));

        List<Message> springAIMessages = new ArrayList<>();

        for (ChatMessage chatMessage : all) {

            switch (chatMessage.getMessageType()) {

                case USER ->
                        springAIMessages.add(
                                new UserMessage(chatMessage.getContent()));

                case ASSISTANT ->
                        springAIMessages.add(
                                new AssistantMessage(chatMessage.getContent()));

                case SYSTEM ->
                        springAIMessages.add(
                                new SystemMessage(chatMessage.getContent()));
            }
        }

        return springAIMessages;
    }

    @Transactional
    public void clear(String conversationId) {

        chatMessageRepository.deleteByConversation_Id(conversationId);
    }
}
