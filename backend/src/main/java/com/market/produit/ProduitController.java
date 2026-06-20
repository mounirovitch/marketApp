package com.market.produit;

import jakarta.validation.Valid;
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

    // TODO-EXO-B5 : transformer cet endpoint en endpoint paginé (Pageable + Page<ProduitDto>)
    @GetMapping
    public List<ProduitDto> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public ProduitDto findById(@PathVariable Long id) {
        return service.findById(id);
    }

    // TODO-EXO-D2 : la validation n'est PAS appliquée ici (le @Valid est manquant).
    // On peut donc créer un produit avec un libellé vide ou un prix négatif.
    // Corriger en ajoutant @Valid (et vérifier le retour d'erreur 400, cf. B4).
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProduitDto create(@RequestBody ProduitRequest request) {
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

    // TODO-EXO-J3 : endpoint du top des produits les plus vendus (appelle service.topVendus)
    @GetMapping("/top-vendus")
    public List<ProduitDto> topVendus(@RequestParam(defaultValue = "5") int limite) {
        return service.topVendus(limite);
    }
}
