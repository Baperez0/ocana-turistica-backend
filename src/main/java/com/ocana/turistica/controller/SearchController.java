package com.ocana.turistica.controller;

import com.ocana.turistica.dto.SearchResultDTO;
import com.ocana.turistica.service.SearchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/search")
public class SearchController {

    @Autowired
    private SearchService searchService;

    @GetMapping
    public ResponseEntity<Page<SearchResultDTO>> search(
            @RequestParam String q,
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, Math.min(Math.max(size, 1), 100));
        Page<SearchResultDTO> results = searchService.search(q, type, pageable);

        return ResponseEntity.ok(results);
    }
}
