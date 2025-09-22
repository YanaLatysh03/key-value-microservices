package com.yanalatysh.rabbit.rabbit;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@Component
public class ValueConsumer {
    private final RedisTemplate<String, String> redisTemplate;
    private final KeyValueRepository repository;

    public ValueConsumer(RedisTemplate<String, String> redisTemplate, KeyValueRepository repository) {
        this.redisTemplate = redisTemplate;
        this.repository = repository;
    }

    @RabbitListener(queues = "value.queue")
    public void receive(String keyValue) throws JsonProcessingException {
        ObjectMapper objectMapper = new ObjectMapper();
        var data = objectMapper.readValue(keyValue, KeyValue.class);

        if (repository.existsById(data.key())) {
            // Удаляем из Redis кеш
            redisTemplate.delete(data.key());
        }

        var savedData =  repository.save(new KeyValueEntity(
                data.key(),
                data.value()
        ));

        // Удаляем из Redis кеш
        redisTemplate.delete(data.key());
    }
}
