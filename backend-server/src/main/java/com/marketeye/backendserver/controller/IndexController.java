package com.marketeye.backendserver.controller;

import com.marketeye.backendserver.dto.index.IndexResponse;
import com.marketeye.backendserver.service.IndexService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/indices")
public class IndexController {

    private final IndexService indexService;

    @GetMapping
    public ResponseEntity<List<IndexResponse>> getAllIndices() {
        return ResponseEntity.ok(indexService.getAllIndices());
    }

    @GetMapping("/{market}")
    public ResponseEntity<IndexResponse> getIndex(@PathVariable String market) {
        return ResponseEntity.ok(indexService.getIndex(market));
    }
}
