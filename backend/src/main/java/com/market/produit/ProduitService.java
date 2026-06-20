package com.market.produit;

import com.market.common.exception.BusinessException;
import com.market.common.exception.ResourceNotFoundException;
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

    @Transactional(readOnly = true)
    public List<ProduitDto> findAll() {
        // TODO-EXO-B5 : Pagination + tri
        // Remplacer ce findAll() (qui retourne TOUS les produits) par une
        // version paginée et triable : la méthode doit accepter un Pageable et
        // retourner un Page<ProduitDto>. Adapter aussi le controller.
        return repository.findAll().stream().map(ProduitDto::from).toList();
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

    @Transactional(readOnly = true)
    public List<ProduitDto> topVendus(int limite) {
        // TODO-EXO-J3 : Top des produits les plus vendus
        // Implémenter en s'appuyant sur la requête à écrire dans le repository
        // (somme des quantités par produit, tri décroissant, limité à `limite`).
        throw new UnsupportedOperationException("TODO-EXO-J3 : top des produits les plus vendus non implémenté");
    }

    private void apply(Produit produit, ProduitRequest request) {
        produit.setLibelle(request.libelle());
        produit.setDescription(request.description());
        produit.setPrixUnitaire(request.prixUnitaire());
        produit.setStock(request.stock());
        produit.setReference(request.reference());
    }
}
