package com.yanalatysh.keyvalueproject.keyvalue;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@Service
public class KeyValueService {
    private final RedisTemplate<String, String> redisTemplate;
    private final KeyValueRepository repository;
    private final RabbitTemplate rabbitTemplate;

    public KeyValueService(RedisTemplate<String, String> redisTemplate, KeyValueRepository repository, RabbitTemplate rabbitTemplate) {
        this.redisTemplate = redisTemplate;
        this.repository = repository;
        this.rabbitTemplate = rabbitTemplate;
    }

    public String getValueByKey(String key) {
        // 1. Попробовать получить из Redis
        String cachedValue = redisTemplate.opsForValue().get(key);
        if (cachedValue != null) {
            return cachedValue;
        }

        // 2. Если нет — получить из базы
        var entity = repository.findByKey(key);
        if (entity.isPresent()) {
            String value = entity.get().getValue();
            // 3. Сохранить в Redis
            redisTemplate.opsForValue().set(key, value);
            return value;
        }

        // 4. Если нет в базе — вернуть null или 404
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Key not found");
    }

    public Map<String, String> createNewData(KeyValue newData) throws JsonProcessingException {
        ObjectMapper objectMapper = new ObjectMapper();
        String jsonString = objectMapper.writeValueAsString(newData);
        rabbitTemplate.convertAndSend("value.exchange", "value.routing.key", jsonString);
        return Map.of(newData.key(), newData.value());
    }
}
