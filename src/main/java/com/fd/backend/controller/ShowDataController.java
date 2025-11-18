package com.fd.backend.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/showdata", produces = MediaType.APPLICATION_JSON_VALUE)
@Slf4j
public class ShowDataController {
    @GetMapping("/resource")
    public ResponseEntity<String> resource() {
        return ResponseEntity.ok().body("resource");
    }
}
