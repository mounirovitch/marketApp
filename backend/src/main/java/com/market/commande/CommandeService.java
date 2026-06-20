package com.market.commande;

import com.market.client.Client;
import com.market.client.ClientRepository;
import com.market.common.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Service de gestion des commandes.
 *
 * La partie LECTURE (findAll / findById) est fournie comme base fonctionnelle.
 * Plusieurs comportements sont laissés volontairement à implémenter par les
 * candidats (voir les TODO-EXO-* ci-dessous et le fichier docs/ENONCE.md).
 */
@Service
@Transactional
public class CommandeService {

    private final CommandeRepository repository;
    private final ClientRepository clientRepository;

    public CommandeService(CommandeRepository repository, ClientRepository clientRepository) {
        this.repository = repository;
        this.clientRepository = clientRepository;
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
        // TODO-EXO-J5 : Corriger le problème N+1
        // Ce findById() charge la commande, puis le mapping (toDetail) parcourt
        // les lignes et accède au produit de chaque ligne en LAZY → 1 requête SQL
        // par ligne (problème N+1, visible dans les logs SQL).
        // Remplacer par l'appel à une méthode du repository utilisant JOIN FETCH
        // (ou @EntityGraph) afin de tout charger en une seule requête.
        Commande commande = repository.findById(id)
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
        // TODO-EXO-J1 : Création d'une commande
        // Implémenter la création complète :
        //   1. Charger le client (404 si introuvable).
        //   2. Pour chaque ligne : charger le produit (404 si introuvable),
        //      vérifier le stock disponible (BusinessException si insuffisant),
        //      décrémenter le stock, et HISTORISER le prix unitaire du produit
        //      au moment de la commande (cf. champ LigneCommande.prixUnitaire).
        //   3. Calculer le montant total (cf. TODO-EXO-J4 / méthode recalculerMontant).
        //   4. Sauvegarder la commande (les lignes sont en cascade) et retourner
        //      le détail.
        throw new UnsupportedOperationException("TODO-EXO-J1 : création de commande non implémentée");
    }

    public CommandeDetailDto changerStatut(Long id, StatutCommande nouveauStatut) {
        // TODO-EXO-J4 : Changement de statut + règles de transition
        // - Récupérer la commande (404 si introuvable).
        // - Autoriser uniquement les transitions valides :
        //     EN_ATTENTE -> VALIDEE | ANNULEE
        //     VALIDEE    -> EXPEDIEE | ANNULEE
        //     EXPEDIEE   -> (aucune)
        //     ANNULEE    -> (aucune)
        //   Lever une BusinessException si la transition est interdite.
        // - Bonus : si la commande passe à ANNULEE, réincrémenter le stock des
        //   produits concernés.
        throw new UnsupportedOperationException("TODO-EXO-J4 : changement de statut non implémenté");
    }

    /**
     * Recalcule le montant total d'une commande à partir de ses lignes.
     * Fourni comme aide pour TODO-EXO-J1 et TODO-EXO-J4.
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
