package com.market.produit;

import com.market.common.exception.BusinessException;
import com.market.common.exception.ResourceNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ProduitService {

    private final ProduitRepository repository;

    public ProduitService(ProduitRepository repository) {
        this.repository = repository;
    }

    // EXO-B5 (corrigé) : pagination + tri déléguée au repository.
    @Transactional(readOnly = true)
    public Page<ProduitDto> findAll(Pageable pageable) {
        return repository.findAll(pageable).map(ProduitDto::from);
    }

    @Transactional(readOnly = true)
    public ProduitDto findById(Long id) {
        return repository.findById(id)
                .map(ProduitDto::from)
                .orElseThrow(() -> ResourceNotFoundException.of("Produit", id));
    }

    public ProduitDto create(ProduitRequest request) {
        if (repository.existsByReference(request.reference())) {
            throw new BusinessException("Un produit existe déjà avec la référence " + request.reference());
        }
        Produit produit = new Produit();
        apply(produit, request);
        return ProduitDto.from(repository.save(produit));
    }

    public ProduitDto update(Long id, ProduitRequest request) {
        Produit produit = repository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Produit", id));
        apply(produit, request);
        return ProduitDto.from(repository.save(produit));
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw ResourceNotFoundException.of("Produit", id);
        }
        repository.deleteById(id);
    }

    // EXO-J3 (corrigé) : top des produits les plus vendus.
    @Transactional(readOnly = true)
    public List<ProduitDto> topVendus(int limite) {
        return repository.findTopVendus(PageRequest.of(0, limite)).stream()
                .map(ProduitDto::from)
                .toList();
    }

    private void apply(Produit produit, ProduitRequest request) {
        produit.setLibelle(request.libelle());
        produit.setDescription(request.description());
        produit.setPrixUnitaire(request.prixUnitaire());
        produit.setStock(request.stock());
        produit.setReference(request.reference());
    }
}
