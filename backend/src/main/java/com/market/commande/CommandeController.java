package com.market.commande;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/commandes")
public class CommandeController {

    private final CommandeService service;

    public CommandeController(CommandeService service) {
        this.service = service;
    }

    @GetMapping
    public List<CommandeResumeDto> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public CommandeDetailDto findById(@PathVariable Long id) {
        return service.findDetailById(id);
    }

    // Dépend de TODO-EXO-J1 (CommandeService.create)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CommandeDetailDto create(@Valid @RequestBody CreateCommandeRequest request) {
        return service.create(request);
    }

    // Dépend de TODO-EXO-J4 (CommandeService.changerStatut)
    @PatchMapping("/{id}/statut")
    public CommandeDetailDto changerStatut(@PathVariable Long id,
                                           @Valid @RequestBody ChangeStatutRequest request) {
        return service.changerStatut(id, request.statut());
    }
}
