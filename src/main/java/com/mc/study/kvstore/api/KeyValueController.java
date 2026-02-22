package com.mc.study.kvstore.api;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.mc.study.kvstore.service.KeyValueService;

@RestController
@RequestMapping("/kv")
public class KeyValueController {

    private static final Logger logger = LoggerFactory.getLogger(KeyValueController.class);
    private final KeyValueService service;

    public KeyValueController(KeyValueService service) {
        this.service = service;
    }

    @PutMapping("/{key}")
    public ResponseEntity<Void> put(@PathVariable String key,
            @RequestBody PutRequest request) {
        logger.info("Received PUT request for key: {}, value: {}", key, request.value());
        service.put(key, request.value());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/{key}")
    public ResponseEntity<GetResponse> get(@PathVariable String key) {
        return service.get(key)
                .map(value -> ResponseEntity.ok(new GetResponse(value)))
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{key}")
    public ResponseEntity<Void> delete(@PathVariable String key) {
        service.delete(key);
        return ResponseEntity.noContent().build();
    }
}