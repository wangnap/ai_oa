package com.mdkj.ai.oa.ai.memory;

import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.ChatMessageDeserializer;
import dev.langchain4j.data.message.ChatMessageSerializer;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;
import dev.langchain4j.store.memory.chat.InMemoryChatMemoryStore;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;

@Component
public class RedisChatMemoryStore implements ChatMemoryStore {

    private static final String KEY_PREFIX = "ai:chat-memory:";
    private static final Duration TTL = Duration.ofHours(12);

    private final StringRedisTemplate redisTemplate;
    private final InMemoryChatMemoryStore fallbackStore = new InMemoryChatMemoryStore();

    public RedisChatMemoryStore(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public List<ChatMessage> getMessages(Object memoryId) {
        try {
            String json = redisTemplate.opsForValue().get(key(memoryId));
            if (json == null || json.trim().isEmpty()) {
                return fallbackStore.getMessages(memoryId);
            }
            return ChatMessageDeserializer.messagesFromJson(json);
        } catch (RuntimeException exception) {
            return fallbackStore.getMessages(memoryId);
        }
    }

    @Override
    public void updateMessages(Object memoryId, List<ChatMessage> messages) {
        fallbackStore.updateMessages(memoryId, messages);
        try {
            redisTemplate.opsForValue().set(key(memoryId), ChatMessageSerializer.messagesToJson(messages), TTL);
        } catch (RuntimeException ignored) {
            // Redis is optional in local development; fallbackStore keeps the current JVM session usable.
        }
    }

    @Override
    public void deleteMessages(Object memoryId) {
        fallbackStore.deleteMessages(memoryId);
        try {
            redisTemplate.delete(key(memoryId));
        } catch (RuntimeException ignored) {
            // Redis is optional in local development.
        }
    }

    private String key(Object memoryId) {
        return KEY_PREFIX + String.valueOf(memoryId);
    }
}
