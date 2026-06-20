package com.market.produit;

import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/produits")
public class ProduitController {

    private final ProduitService service;

    public ProduitController(ProduitService service) {
        this.service = service;
    }

    // EXO-B5 (corrigé) : endpoint paginé et triable.
    // Ex : GET /api/produits?page=0&size=2&sort=prixUnitaire,desc
    @GetMapping
    public Page<ProduitDto> findAll(Pageable pageable) {
        return service.findAll(pageable);
    }

    @GetMapping("/{id}")
    public ProduitDto findById(@PathVariable Long id) {
        return service.findById(id);
    }

    // EXO-D2 (corrigé) : @Valid applique les contraintes de ProduitRequest.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProduitDto create(@Valid @RequestBody ProduitRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public ProduitDto update(@PathVariable Long id, @Valid @RequestBody ProduitRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    // EXO-J3 (corrigé) : top des produits les plus vendus.
    @GetMapping("/top-vendus")
    public List<ProduitDto> topVendus(@RequestParam(defaultValue = "5") int limite) {
        return service.topVendus(limite);
    }
}
