package com.market.commande;

import com.market.client.Client;
import com.market.client.ClientRepository;
import com.market.common.exception.BusinessException;
import com.market.common.exception.ResourceNotFoundException;
import com.market.produit.Produit;
import com.market.produit.ProduitRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Service de gestion des commandes.
 *
 * Version CORRIGÉE des exercices J1, J4 et J5.
 */
@Service
@Transactional
public class CommandeService {

    private final CommandeRepository repository;
    private final ClientRepository clientRepository;
    private final ProduitRepository produitRepository;

    public CommandeService(CommandeRepository repository,
                           ClientRepository clientRepository,
                           ProduitRepository produitRepository) {
        this.repository = repository;
        this.clientRepository = clientRepository;
        this.produitRepository = produitRepository;
    }

    @Transactional(readOnly = true)
    public List<CommandeResumeDto> findAll() {
        return repository.findAll().stream().map(this::toResume).toList();
    }

    @Transactional(readOnly = true)
    public CommandeResumeDto findResumeById(Long id) {
        return repository.findById(id)
                .map(this::toResume)
                .orElseThrow(() -> ResourceNotFoundException.of("Commande", id));
    }

    @Transactional(readOnly = true)
    public CommandeDetailDto findDetailById(Long id) {
        // EXO-J5 (corrigé) : chargement en une seule requête (JOIN FETCH).
        Commande commande = repository.findDetailById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Commande", id));
        return toDetail(commande);
    }

    @Transactional(readOnly = true)
    public List<CommandeResumeDto> findByClientId(Long clientId) {
        if (!clientRepository.existsById(clientId)) {
            throw ResourceNotFoundException.of("Client", clientId);
        }
        return repository.findByClientId(clientId).stream().map(this::toResume).toList();
    }

    public CommandeDetailDto create(CreateCommandeRequest request) {
        // EXO-J1 (corrigé) : création complète d'une commande.
        Client client = clientRepository.findById(request.clientId())
                .orElseThrow(() -> ResourceNotFoundException.of("Client", request.clientId()));

        Commande commande = new Commande();
        commande.setClient(client);

        for (LigneRequest ligneRequest : request.lignes()) {
            Produit produit = produitRepository.findById(ligneRequest.produitId())
                    .orElseThrow(() -> ResourceNotFoundException.of("Produit", ligneRequest.produitId()));

            if (produit.getStock() < ligneRequest.quantite()) {
                throw new BusinessException(
                        "Stock insuffisant pour le produit " + produit.getLibelle()
                                + " (disponible : " + produit.getStock()
                                + ", demandé : " + ligneRequest.quantite() + ")");
            }

            produit.setStock(produit.getStock() - ligneRequest.quantite());

            LigneCommande ligne = new LigneCommande();
            ligne.setProduit(produit);
            ligne.setQuantite(ligneRequest.quantite());
            ligne.setPrixUnitaire(produit.getPrixUnitaire()); // prix historisé
            commande.addLigne(ligne);
        }

        commande.setMontantTotal(recalculerMontant(commande));
        Commande saved = repository.save(commande);
        return toDetail(saved);
    }

    public CommandeDetailDto changerStatut(Long id, StatutCommande nouveauStatut) {
        // EXO-J4 (corrigé) : changement de statut + règles de transition.
        Commande commande = repository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Commande", id));

        if (!transitionAutorisee(commande.getStatut(), nouveauStatut)) {
            throw new BusinessException(
                    "Transition de statut interdite : " + commande.getStatut() + " -> " + nouveauStatut);
        }

        // Bonus : restituer le stock si la commande est annulée.
        if (nouveauStatut == StatutCommande.ANNULEE) {
            for (LigneCommande ligne : commande.getLignes()) {
                Produit produit = ligne.getProduit();
                produit.setStock(produit.getStock() + ligne.getQuantite());
            }
        }

        commande.setStatut(nouveauStatut);
        return toDetail(repository.save(commande));
    }

    private boolean transitionAutorisee(StatutCommande actuel, StatutCommande cible) {
        return switch (actuel) {
            case EN_ATTENTE -> cible == StatutCommande.VALIDEE || cible == StatutCommande.ANNULEE;
            case VALIDEE -> cible == StatutCommande.EXPEDIEE || cible == StatutCommande.ANNULEE;
            case EXPEDIEE, ANNULEE -> false;
        };
    }

    /**
     * Recalcule le montant total d'une commande à partir de ses lignes.
     */
    BigDecimal recalculerMontant(Commande commande) {
        return commande.getLignes().stream()
                .map(l -> l.getPrixUnitaire().multiply(BigDecimal.valueOf(l.getQuantite())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private CommandeResumeDto toResume(Commande c) {
        return new CommandeResumeDto(
                c.getId(),
                c.getClient().getId(),
                c.getClient().getNom() + " " + c.getClient().getPrenom(),
                c.getDateCommande(),
                c.getStatut(),
                c.getMontantTotal(),
                c.getLignes().size()
        );
    }

    private CommandeDetailDto toDetail(Commande c) {
        List<LigneDto> lignes = c.getLignes().stream()
                .map(l -> new LigneDto(
                        l.getId(),
                        l.getProduit().getId(),
                        l.getProduit().getLibelle(),
                        l.getQuantite(),
                        l.getPrixUnitaire(),
                        l.getPrixUnitaire().multiply(BigDecimal.valueOf(l.getQuantite()))
                ))
                .toList();
        return new CommandeDetailDto(
                c.getId(),
                c.getClient().getId(),
                c.getClient().getNom() + " " + c.getClient().getPrenom(),
                c.getDateCommande(),
                c.getStatut(),
                c.getMontantTotal(),
                lignes
        );
    }
}
