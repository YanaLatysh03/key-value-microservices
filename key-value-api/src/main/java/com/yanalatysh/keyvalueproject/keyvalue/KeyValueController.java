package com.yanalatysh.keyvalueproject.keyvalue;

import com.fasterxml.jackson.core.JsonProcessingException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/database")
public class KeyValueController {

    private final KeyValueRepository repository;
    private final Logger log = LoggerFactory.getLogger(KeyValueController.class);
    private final KeyValueService service;

    public KeyValueController(KeyValueRepository repository, KeyValueService service) {
        this.repository = repository;
        this.service = service;
    }

    @GetMapping("/data")
    public Map<String, String> getAllData() {
        log.info("Called getAllData method");

        return  repository.findAll()
                .stream()
                .collect(Collectors.toMap(
                        KeyValueEntity::getKey,
                        KeyValueEntity::getValue
                        ));
    }

    @GetMapping("/value")
    public String getDataByKey(
            @RequestParam(name = "key") String key
    ) {
        log.info("Called getDataByKey method key = " + key);
        return service.getValueByKey(key);
    }

    @PostMapping("/value")
    public Map<String, String> createNewData(
            @RequestBody KeyValue keyValue
    ) throws JsonProcessingException {
        log.info("Called createNewData method");
        return service.createNewData(keyValue);
    }
}
