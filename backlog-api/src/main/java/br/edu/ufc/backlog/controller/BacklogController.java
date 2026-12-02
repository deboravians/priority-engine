package br.edu.ufc.backlog.controller;

import br.edu.priority.core.SelectionResult;
import br.edu.ufc.backlog.dto.BacklogRequest;
import br.edu.ufc.backlog.model.BacklogItem;
import br.edu.ufc.backlog.service.BacklogService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/backlog")
public class BacklogController {
    private final BacklogService service;

    public BacklogController(BacklogService service) {
        this.service = service;
    }

    @GetMapping("/examples")
    public BacklogRequest examples() {
        return service.examples();
    }

    @PostMapping("/prioritize")
    public SelectionResult<BacklogItem> prioritize(@Valid @RequestBody BacklogRequest request) {
        return service.prioritize(request);
    }
}
